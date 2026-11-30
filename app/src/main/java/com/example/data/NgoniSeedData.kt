package com.example.data

import com.example.model.NgoniCommentUi
import com.example.model.NgoniCreatorUi
import com.example.model.NgoniValidation
import com.example.model.NgoniVideoItem

object NgoniSeedData {
    private const val SAMPLE_BASE = "https://storage.googleapis.com/gtv-videos-bucket/sample/"
    private const val HOUR_MS = 3_600_000L

    data class SeedCreator(
        val userId: String,
        val username: String,
        val displayName: String,
        val bio: String,
        val avatarColorHex: String
    )

    data class SeedVideo(
        val id: String,
        val userId: String,
        val authorUsername: String,
        val authorDisplayName: String,
        val authorColorHex: String,
        val videoUri: String,
        val caption: String,
        val hoursAgo: Long,
        val baseLikesCount: Long,
        val baseSharesCount: Long
    )

    val creators: List<SeedCreator> = listOf(
        SeedCreator(
            userId = "u_amani",
            username = "amani.dance",
            displayName = "Amani Dance",
            bio = "Ngoma za Pwani \uD83C\uDF34 | Dar es Salaam",
            avatarColorHex = "#FFC145"
        ),
        SeedCreator(
            userId = "u_zawadi",
            username = "zawadi_chef",
            displayName = "Zawadi Mapishi",
            bio = "Mapishi ya nyumbani kwa kila mtu \uD83C\uDF72",
            avatarColorHex = "#10C98F"
        ),
        SeedCreator(
            userId = "u_juma",
            username = "juma.comedy",
            displayName = "Juma Vichekesho",
            bio = "Kucheka ni dawa \uD83D\uDE02",
            avatarColorHex = "#FF5A5F"
        ),
        SeedCreator(
            userId = "u_neema",
            username = "neema.safari",
            displayName = "Neema Safari",
            bio = "Tanzania ni nzuri \uD83E\uDD81 Serengeti | Zanzibar",
            avatarColorHex = "#7C6CFF"
        )
    )

    private val baseTime = System.currentTimeMillis()

    val videos: List<SeedVideo> = listOf(
        SeedVideo(
            id = "v1",
            userId = "u_amani",
            authorUsername = "amani.dance",
            authorDisplayName = "Amani Dance",
            authorColorHex = "#FFC145",
            videoUri = "${SAMPLE_BASE}ForBiggerBlazes.mp4",
            caption = "Ngoma ya Pwani leo jioni \uD83D\uDD25 #ngoma #pwani #dar",
            hoursAgo = 1L,
            baseLikesCount = 3L,
            baseSharesCount = 4L
        ),
        SeedVideo(
            id = "v2",
            userId = "u_zawadi",
            authorUsername = "zawadi_chef",
            authorDisplayName = "Zawadi Mapishi",
            authorColorHex = "#10C98F",
            videoUri = "${SAMPLE_BASE}ForBiggerFun.mp4",
            caption = "Pilau ya Zanzibar hatua kwa hatua \uD83C\uDF5A #mapishi #pilau #zanzibar",
            hoursAgo = 3L,
            baseLikesCount = 2L,
            baseSharesCount = 9L
        ),
        SeedVideo(
            id = "v3",
            userId = "u_juma",
            authorUsername = "juma.comedy",
            authorDisplayName = "Juma Vichekesho",
            authorColorHex = "#FF5A5F",
            videoUri = "${SAMPLE_BASE}ForBiggerMeltdowns.mp4",
            caption = "Nikiambiwa kuna foleni Morogoro Road \uD83D\uDE02 #vichekesho #dar",
            hoursAgo = 6L,
            baseLikesCount = 1L,
            baseSharesCount = 2L
        ),
        SeedVideo(
            id = "v4",
            userId = "u_neema",
            authorUsername = "neema.safari",
            authorDisplayName = "Neema Safari",
            authorColorHex = "#7C6CFF",
            videoUri = "${SAMPLE_BASE}ForBiggerEscapes.mp4",
            caption = "Machweo ya kuvutia Serengeti \uD83E\uDD81 #safari #serengeti #tanzania",
            hoursAgo = 9L,
            baseLikesCount = 3L,
            baseSharesCount = 12L
        ),
        SeedVideo(
            id = "v5",
            userId = "u_amani",
            authorUsername = "amani.dance",
            authorDisplayName = "Amani Dance",
            authorColorHex = "#FFC145",
            videoUri = "${SAMPLE_BASE}ForBiggerJoyrides.mp4",
            caption = "Mazoezi ya asubuhi na timu yangu \uD83D\uDC83 #ngoma #mazoezi",
            hoursAgo = 14L,
            baseLikesCount = 0L,
            baseSharesCount = 0L
        )
    )

    val comments: List<NgoniCommentUi> = listOf(
        NgoniCommentUi(
            id = "seed_c1",
            videoId = "v1",
            userId = "u_zawadi",
            authorUsername = "zawadi_chef",
            authorColorHex = "#10C98F",
            text = "Moto sana! \uD83D\uDD25\uD83D\uDD25",
            createdAtMillis = baseTime - HOUR_MS / 2
        ),
        NgoniCommentUi(
            id = "seed_c2",
            videoId = "v4",
            userId = "u_juma",
            authorUsername = "juma.comedy",
            authorColorHex = "#FF5A5F",
            text = "Tanzania ni nzuri kweli \uD83D\uDE0D",
            createdAtMillis = baseTime - 5 * HOUR_MS
        )
    )

    fun toSeedVideoItem(
        seed: SeedVideo,
        likedByMe: Boolean,
        followingAuthor: Boolean,
        extraCommentsCount: Long,
        extraSharesCount: Long
    ): NgoniVideoItem {
        val seedCommentCount = comments.count { it.videoId == seed.id }.toLong()
        return NgoniVideoItem(
            id = seed.id,
            userId = seed.userId,
            authorUsername = seed.authorUsername,
            authorDisplayName = seed.authorDisplayName,
            authorColorHex = seed.authorColorHex,
            authorAvatarUri = "",
            videoUri = seed.videoUri,
            mediaType = com.example.model.NgoniMediaType.VIDEO,
            caption = seed.caption,
            tags = NgoniValidation.extractTags(seed.caption),
            likesCount = seed.baseLikesCount + if (likedByMe) 1L else 0L,
            commentsCount = seedCommentCount + extraCommentsCount,
            sharesCount = seed.baseSharesCount + extraSharesCount,
            createdAtMillis = baseTime - seed.hoursAgo * HOUR_MS,
            likedByMe = likedByMe,
            followingAuthor = followingAuthor,
            communityPost = false
        )
    }

    fun toSeedCreatorUi(
        seed: SeedCreator,
        followedByMe: Boolean,
        totalLikesCount: Long
    ): NgoniCreatorUi = NgoniCreatorUi(
        userId = seed.userId,
        username = seed.username,
        displayName = seed.displayName,
        bio = seed.bio,
        avatarColorHex = seed.avatarColorHex,
        avatarUri = "",
        followersCount = if (followedByMe) 1L else 0L,
        followingCount = 0L,
        totalLikesCount = totalLikesCount,
        followedByMe = followedByMe
    )
}
