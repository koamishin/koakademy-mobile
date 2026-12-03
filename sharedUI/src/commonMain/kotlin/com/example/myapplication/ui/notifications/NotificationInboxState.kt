package com.example.myapplication.ui.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoNotificationFeed
import com.example.myapplication.ui.KoNotificationItem
import com.example.myapplication.ui.KoNotificationMutationResult
import com.example.myapplication.ui.KoPusherRealtimeConfig
import com.example.myapplication.ui.PusherConnectionState
import com.example.myapplication.ui.sampleNotifications

enum class NotificationFilter(
    val label: String,
    val apiStatus: String,
) {
    All("All", "all"),
    Unread("Unread", "unread"),
    Read("Read", "read"),
}

enum class NotificationClearScope(
    val apiValue: String,
) {
    Read("read"),
    All("all"),
}

internal data class NotificationInboxSnapshot(
    val items: List<KoNotificationItem>,
    val unreadCount: Int,
    val totalCount: Int,
    val currentPage: Int,
    val lastPage: Int,
    val generation: Long,
)

internal data class NotificationDeleteSnapshot(
    val item: KoNotificationItem,
    val index: Int,
    val generation: Long,
)

internal data class NotificationReadToggleSnapshot(
    val itemId: String,
    val previousReadAt: String?,
    val generation: Long,
)

/**
 * Hoisted, race-safe state holder for the in-app Notification Center.
 *
 * Lives on `PortalSessionState` above the Portal/Profile navigation boundary so:
 * - Opening Profile never drops notifications or cancels in-flight read/delete/clear actions.
 * - Toggling Offline Mode preserves already-loaded live notifications instead of replacing them
 *   with demo sample items.
 * - Stale `GET /api/v1/notifications` responses cannot overwrite newer optimistic mutations.
 * - Failed mutations roll back cleanly and surface structured [KoApiError] diagnostics.
 */
class NotificationInboxState {
    var items by mutableStateOf<List<KoNotificationItem>>(emptyList())
    var unreadCount by mutableIntStateOf(0)
    var totalCount by mutableIntStateOf(0)
    var currentPage by mutableIntStateOf(1)
    var lastPage by mutableIntStateOf(1)
    var filter by mutableStateOf(NotificationFilter.All)
    var loading by mutableStateOf(false)
    var loadingMore by mutableStateOf(false)
    var bulkActionInProgress by mutableStateOf(false)
    var busyItemIds by mutableStateOf<Set<String>>(emptySet())
    var errorMessage by mutableStateOf<String?>(null)
    var errorApiDetail by mutableStateOf<KoApiError?>(null)
    var statusMessage by mutableStateOf<String?>(null)
    var pusherConfig by mutableStateOf(KoPusherRealtimeConfig())
    var pusherState by mutableStateOf(PusherConnectionState.Disabled)

    private var initializedForLive: Boolean? = null
    private var sessionKey: String? = null

    internal var mutationGeneration: Long = 0L
        private set

    internal var fetchGeneration: Long = 0L
        private set

    val readCount: Int
        get() = (totalCount - unreadCount).coerceAtLeast(0)

    val hasMore: Boolean
        get() = currentPage < lastPage

    val visibleItems: List<KoNotificationItem>
        get() = when (filter) {
            NotificationFilter.All -> items
            NotificationFilter.Unread -> items.filter { it.isUnread }
            NotificationFilter.Read -> items.filter { !it.isUnread }
        }

    fun ensureInitialized(isLiveSession: Boolean, currentSessionKey: String?) {
        if (!isLiveSession) {
            if (initializedForLive != false) {
                val sample = sampleNotifications()
                items = sample.items
                unreadCount = sample.unreadCount
                totalCount = sample.total
                currentPage = 1
                lastPage = 1
                filter = NotificationFilter.All
                loading = false
                loadingMore = false
                bulkActionInProgress = false
                busyItemIds = emptySet()
                errorMessage = null
                errorApiDetail = null
                statusMessage = null
                pusherConfig = sample.realtime
                pusherState = PusherConnectionState.Disabled
                initializedForLive = false
                sessionKey = null
            }
            return
        }

        if (initializedForLive != true || sessionKey != currentSessionKey) {
            items = emptyList()
            unreadCount = 0
            totalCount = 0
            currentPage = 1
            lastPage = 1
            filter = NotificationFilter.All
            loading = false
            loadingMore = false
            bulkActionInProgress = false
            busyItemIds = emptySet()
            errorMessage = null
            errorApiDetail = null
            statusMessage = null
            pusherConfig = KoPusherRealtimeConfig()
            pusherState = PusherConnectionState.Disabled
            mutationGeneration = 0L
            fetchGeneration = 0L
            initializedForLive = true
            sessionKey = currentSessionKey
        }
    }

    fun clearFeedback() {
        errorMessage = null
        errorApiDetail = null
        statusMessage = null
    }

    fun dismissError() {
        errorMessage = null
        errorApiDetail = null
    }

    fun dismissStatus() {
        statusMessage = null
    }

    fun selectFilter(next: NotificationFilter): Boolean {
        if (filter == next) return false
        filter = next
        errorMessage = null
        errorApiDetail = null
        return true
    }

    internal fun beginFetch(append: Boolean): Pair<Long, Long> {
        val myFetchGen = ++fetchGeneration
        val startMutationGen = mutationGeneration
        if (append) {
            loadingMore = true
        } else {
            loading = true
            errorMessage = null
            errorApiDetail = null
        }
        return myFetchGen to startMutationGen
    }

    internal fun applyFetchResult(
        result: KoApiResult<KoNotificationFeed>,
        requestedFilter: NotificationFilter,
        page: Int,
        append: Boolean,
        myFetchGen: Long,
        startMutationGen: Long,
    ) {
        val isLatestFetch = myFetchGen == fetchGeneration
        if (isLatestFetch) {
            if (append) loadingMore = false else loading = false
        }

        when (result) {
            is KoApiResult.Success -> {
                val feed = result.value
                if (feed.realtime.isUsable) {
                    pusherConfig = feed.realtime
                }
                // Discard stale GET responses if a newer fetch started, the filter changed,
                // or the user performed a read/unread/delete/clear mutation while GET was in flight.
                if (!isLatestFetch || requestedFilter != filter || startMutationGen != mutationGeneration) {
                    return
                }
                val merged = if (append && page > 1) {
                    (items + feed.items).distinctBy { it.id }
                } else {
                    feed.items.distinctBy { it.id }
                }
                items = merged
                unreadCount = feed.unreadCount.coerceAtLeast(0)
                totalCount = when (requestedFilter) {
                    NotificationFilter.All -> maxOf(feed.total, feed.unreadCount, merged.size)
                    NotificationFilter.Read -> maxOf(feed.total + feed.unreadCount, merged.size)
                    NotificationFilter.Unread -> maxOf(totalCount, feed.total, feed.unreadCount, merged.size)
                }
                currentPage = feed.currentPage.coerceAtLeast(1)
                lastPage = feed.lastPage.coerceAtLeast(currentPage)
                errorMessage = null
                errorApiDetail = null
            }

            is KoApiResult.Failure -> {
                if (isLatestFetch && !result.unsupported) {
                    errorMessage = result.message
                    errorApiDetail = result.error
                }
            }
        }
    }

    fun applyRealtimeIncoming(incoming: KoNotificationItem) {
        val alreadyExists = items.any { it.id == incoming.id }
        if (filter != NotificationFilter.Read) {
            items = listOf(incoming) + items.filterNot { it.id == incoming.id }
        }
        if (!alreadyExists) {
            unreadCount += 1
            totalCount = maxOf(totalCount + 1, unreadCount, items.size)
        }
    }

    internal fun beginMarkRead(item: KoNotificationItem): NotificationReadToggleSnapshot? {
        if (!item.isUnread || bulkActionInProgress || item.id in busyItemIds) return null
        val gen = ++mutationGeneration
        busyItemIds = busyItemIds + item.id
        errorMessage = null
        errorApiDetail = null
        statusMessage = null
        items = items.map {
            if (it.id == item.id) it.copy(readAt = "Just now") else it
        }
        unreadCount = (unreadCount - 1).coerceAtLeast(0)
        return NotificationReadToggleSnapshot(
            itemId = item.id,
            previousReadAt = item.readAt,
            generation = gen,
        )
    }

    internal fun completeMarkRead(
        snapshot: NotificationReadToggleSnapshot,
        result: KoApiResult<KoNotificationMutationResult>,
    ) {
        busyItemIds = busyItemIds - snapshot.itemId
        when (result) {
            is KoApiResult.Success -> {
                val res = result.value
                if (!res.readAt.isNullOrBlank()) {
                    items = items.map {
                        if (it.id == snapshot.itemId) it.copy(readAt = res.readAt) else it
                    }
                }
                if (snapshot.generation == mutationGeneration) {
                    res.unreadCount?.let { unreadCount = it.coerceAtLeast(0) }
                    res.total?.let { totalCount = maxOf(it, unreadCount) }
                }
            }

            is KoApiResult.Failure -> {
                // Roll back optimistic read state
                items = items.map {
                    if (it.id == snapshot.itemId) it.copy(readAt = snapshot.previousReadAt) else it
                }
                unreadCount = (unreadCount + 1).coerceAtMost(maxOf(totalCount, items.size, unreadCount + 1))
                errorMessage = result.message
                errorApiDetail = result.error
            }
        }
    }

    internal fun beginMarkUnread(item: KoNotificationItem): NotificationReadToggleSnapshot? {
        if (item.isUnread || bulkActionInProgress || item.id in busyItemIds) return null
        val gen = ++mutationGeneration
        busyItemIds = busyItemIds + item.id
        errorMessage = null
        errorApiDetail = null
        statusMessage = null
        items = items.map {
            if (it.id == item.id) it.copy(readAt = null) else it
        }
        unreadCount += 1
        totalCount = maxOf(totalCount, unreadCount, items.size)
        return NotificationReadToggleSnapshot(
            itemId = item.id,
            previousReadAt = item.readAt,
            generation = gen,
        )
    }

    internal fun completeMarkUnread(
        snapshot: NotificationReadToggleSnapshot,
        result: KoApiResult<KoNotificationMutationResult>,
    ) {
        busyItemIds = busyItemIds - snapshot.itemId
        when (result) {
            is KoApiResult.Success -> {
                val res = result.value
                if (snapshot.generation == mutationGeneration) {
                    res.unreadCount?.let { unreadCount = it.coerceAtLeast(0) }
                    res.total?.let { totalCount = maxOf(it, unreadCount) }
                }
                statusMessage = "Marked as unread"
            }

            is KoApiResult.Failure -> {
                // Roll back optimistic unread state
                items = items.map {
                    if (it.id == snapshot.itemId) it.copy(readAt = snapshot.previousReadAt ?: "Read") else it
                }
                unreadCount = (unreadCount - 1).coerceAtLeast(0)
                errorMessage = result.message
                errorApiDetail = result.error
            }
        }
    }

    internal fun beginMarkAllRead(): NotificationInboxSnapshot? {
        if (bulkActionInProgress || (unreadCount <= 0 && items.none { it.isUnread })) return null
        val gen = ++mutationGeneration
        val snap = NotificationInboxSnapshot(
            items = items,
            unreadCount = unreadCount,
            totalCount = totalCount,
            currentPage = currentPage,
            lastPage = lastPage,
            generation = gen,
        )
        bulkActionInProgress = true
        errorMessage = null
        errorApiDetail = null
        statusMessage = null
        items = items.map { item ->
            if (item.isUnread) item.copy(readAt = "Just now") else item
        }
        unreadCount = 0
        return snap
    }

    internal fun completeMarkAllRead(
        snapshot: NotificationInboxSnapshot,
        result: KoApiResult<KoNotificationMutationResult>,
    ) {
        bulkActionInProgress = false
        when (result) {
            is KoApiResult.Success -> {
                val res = result.value
                if (snapshot.generation == mutationGeneration) {
                    unreadCount = (res.unreadCount ?: 0).coerceAtLeast(0)
                    res.total?.let { totalCount = maxOf(it, unreadCount) }
                }
                statusMessage = res.message ?: "All notifications marked as read"
            }

            is KoApiResult.Failure -> {
                if (snapshot.generation == mutationGeneration) {
                    items = snapshot.items
                    unreadCount = snapshot.unreadCount
                    totalCount = snapshot.totalCount
                }
                errorMessage = result.message
                errorApiDetail = result.error
            }
        }
    }

    internal fun beginDelete(item: KoNotificationItem): NotificationDeleteSnapshot? {
        if (bulkActionInProgress || item.id in busyItemIds) return null
        val idx = items.indexOfFirst { it.id == item.id }
        if (idx < 0) return null
        val gen = ++mutationGeneration
        busyItemIds = busyItemIds + item.id
        errorMessage = null
        errorApiDetail = null
        statusMessage = null
        items = items.filterNot { it.id == item.id }
        totalCount = (totalCount - 1).coerceAtLeast(items.size)
        if (item.isUnread) {
            unreadCount = (unreadCount - 1).coerceAtLeast(0)
        }
        return NotificationDeleteSnapshot(item = item, index = idx, generation = gen)
    }

    internal fun completeDelete(
        snapshot: NotificationDeleteSnapshot,
        result: KoApiResult<KoNotificationMutationResult>,
    ) {
        busyItemIds = busyItemIds - snapshot.item.id
        when (result) {
            is KoApiResult.Success -> {
                val res = result.value
                if (snapshot.generation == mutationGeneration) {
                    res.unreadCount?.let { unreadCount = it.coerceAtLeast(0) }
                    res.total?.let { totalCount = maxOf(it, unreadCount) }
                }
                statusMessage = "Notification removed"
            }

            is KoApiResult.Failure -> {
                if (items.none { it.id == snapshot.item.id }) {
                    val restored = items.toMutableList()
                    restored.add(snapshot.index.coerceIn(0, restored.size), snapshot.item)
                    items = restored
                }
                totalCount = maxOf(totalCount + 1, items.size)
                if (snapshot.item.isUnread) {
                    unreadCount = (unreadCount + 1).coerceAtMost(totalCount)
                }
                errorMessage = result.message
                errorApiDetail = result.error
            }
        }
    }

    internal fun beginClear(scope: NotificationClearScope): NotificationInboxSnapshot? {
        if (bulkActionInProgress) return null
        val hasTarget = when (scope) {
            NotificationClearScope.All -> totalCount > 0 || items.isNotEmpty()
            NotificationClearScope.Read -> readCount > 0 || items.any { !it.isUnread }
        }
        if (!hasTarget) return null

        val gen = ++mutationGeneration
        val snap = NotificationInboxSnapshot(
            items = items,
            unreadCount = unreadCount,
            totalCount = totalCount,
            currentPage = currentPage,
            lastPage = lastPage,
            generation = gen,
        )
        bulkActionInProgress = true
        errorMessage = null
        errorApiDetail = null
        statusMessage = null

        when (scope) {
            NotificationClearScope.All -> {
                items = emptyList()
                unreadCount = 0
                totalCount = 0
                currentPage = 1
                lastPage = 1
            }

            NotificationClearScope.Read -> {
                items = items.filter { it.isUnread }
                totalCount = maxOf(unreadCount, items.size)
                if (filter == NotificationFilter.Read) {
                    currentPage = 1
                    lastPage = 1
                }
            }
        }
        return snap
    }

    internal fun completeClear(
        scope: NotificationClearScope,
        snapshot: NotificationInboxSnapshot,
        result: KoApiResult<KoNotificationMutationResult>,
    ) {
        bulkActionInProgress = false
        when (result) {
            is KoApiResult.Success -> {
                val res = result.value
                if (snapshot.generation == mutationGeneration) {
                    res.unreadCount?.let { unreadCount = it.coerceAtLeast(0) }
                    res.total?.let { totalCount = maxOf(it, unreadCount) }
                    if (scope == NotificationClearScope.All && (res.total == null || res.total == 0)) {
                        currentPage = 1
                        lastPage = 1
                    }
                }
                statusMessage = res.message ?: when (scope) {
                    NotificationClearScope.Read -> "Read notifications cleared"
                    NotificationClearScope.All -> "All notifications cleared"
                }
            }

            is KoApiResult.Failure -> {
                if (snapshot.generation == mutationGeneration) {
                    items = snapshot.items
                    unreadCount = snapshot.unreadCount
                    totalCount = snapshot.totalCount
                    currentPage = snapshot.currentPage
                    lastPage = snapshot.lastPage
                }
                errorMessage = result.message
                errorApiDetail = result.error
            }
        }
    }

    /** Convenience for demo/offline preview mutations (no network call). */
    fun finishLocalMutation(message: String? = null, clearItemId: String? = null, clearBulk: Boolean = false) {
        if (clearItemId != null) busyItemIds = busyItemIds - clearItemId
        if (clearBulk) bulkActionInProgress = false
        if (message != null) statusMessage = message
    }
}
