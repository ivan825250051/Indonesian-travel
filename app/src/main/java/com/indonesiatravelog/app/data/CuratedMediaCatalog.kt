package com.indonesiatravelog.app.data

object CuratedMediaCatalog {

    private val islandImages: Map<String, String> = mapOf(
        "java-island" to "https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80",
        "sumatra-island" to "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80",
        "kalimantan-island" to "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80",
        "sulawesi-island" to "https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80",
        "papua-island" to "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80",
        "nusa-islands" to "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80"
    )

    private val provinceBanners: Map<String, String> = mapOf(
        "dki-jakarta" to "https://images.unsplash.com/photo-1555899434-94d1368aa7af?auto=format&fit=crop&w=1000&q=80",
        "banten" to "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80",
        "west-java" to "https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=1000&q=80",
        "central-java" to "https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=1000&q=80",
        "special-region-of-yogyakarta" to "https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=1000&q=80",
        "east-java" to "https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=1000&q=80",
        "aceh" to "https://images.unsplash.com/photo-1506929562872-bb421503ef21?auto=format&fit=crop&w=1000&q=80",
        "north-sumatra" to "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1000&q=80",
        "west-sumatra" to "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1000&q=80",
        "riau" to "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=1000&q=80",
        "jambi" to "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1000&q=80",
        "bengkulu" to "https://images.unsplash.com/photo-1433086966358-54859d0ed716?auto=format&fit=crop&w=1000&q=80",
        "south-sumatra" to "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1000&q=80",
        "lampung" to "https://images.unsplash.com/photo-1505118380757-91f5f5632de0?auto=format&fit=crop&w=1000&q=80",
        "bangka-belitung" to "https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=1000&q=80",
        "riau-islands" to "https://images.unsplash.com/photo-1473116763249-2faaef81ccda?auto=format&fit=crop&w=1000&q=80",
        "west-kalimantan" to "https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=1000&q=80",
        "east-kalimantan" to "https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=1000&q=80",
        "south-kalimantan" to "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1000&q=80",
        "central-kalimantan" to "https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=1000&q=80",
        "north-kalimantan" to "https://images.unsplash.com/photo-1426604966848-d7adac402bff?auto=format&fit=crop&w=1000&q=80",
        "gorontalo" to "https://images.unsplash.com/photo-1518837695005-2083093ee35b?auto=format&fit=crop&w=1000&q=80",
        "west-sulawesi" to "https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=1000&q=80",
        "central-sulawesi" to "https://images.unsplash.com/photo-1499793983690-e29da59ef1c2?auto=format&fit=crop&w=1000&q=80",
        "north-sulawesi" to "https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?auto=format&fit=crop&w=1000&q=80",
        "southeast-sulawesi" to "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80",
        "south-sulawesi" to "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1000&q=80",
        "papua" to "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1000&q=80",
        "west-papua" to "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=1000&q=80",
        "central-papua" to "https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=1000&q=80",
        "highland-papua" to "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1000&q=80",
        "south-papua" to "https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=1000&q=80",
        "southwest-papua" to "https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=1000&q=80",
        "bali" to "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1000&q=80",
        "east-nusa-tenggara" to "https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=1000&q=80",
        "west-nusa-tenggara" to "https://images.unsplash.com/photo-1570789210967-2cac24afeb00?auto=format&fit=crop&w=1000&q=80",
        "maluku" to "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80",
        "north-maluku" to "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=1000&q=80"
    )

    private val destinationThumbs: Map<String, String> = mapOf(
        "borobudur-temple" to "https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80",
        "king-ampat" to "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80",
        "toba-lake" to "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80",
        "mount-bromo" to MOUNT_BROMO_URL,
        "ijen-crater" to "https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80",
        "jayawijaya-mountains" to "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80",
        "ubud" to "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80",
        "prambanan-temple" to "https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=900&q=80",
        "national-monument-monas" to "https://images.unsplash.com/photo-1555899434-94d1368aa7af?auto=format&fit=crop&w=900&q=80",
        "jakarta-old-city" to "https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80",
        "taman-mini-indonesia-indah" to "https://images.unsplash.com/photo-1596422846543-75c6fc197f07?auto=format&fit=crop&w=900&q=80",
        "ancol-dreamland" to "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80",
        "tangkuban-perahu" to "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80",
        "samosir" to "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80"
    )

    private val defaultFoods = listOf(
        "Rendang" to "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=600&q=80",
        "Nasi Goreng" to "https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=600&q=80",
        "Sate Nusantara" to "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80",
        "Soto Tradisional" to "https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80"
    )

    private val curatedGallerySets: Map<String, List<String>> = mapOf(
        "borobudur-temple" to listOf(
            "https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1596422846543-75c6fc197f07?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1583417319070-4a69db38a482?auto=format&fit=crop&w=900&q=80"
        ),
        "mount-bromo" to listOf(
            MOUNT_BROMO_URL,
            "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=900&q=80"
        ),
        "king-ampat" to listOf(
            "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1573790387438-4da905039392?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80"
        ),
        "toba-lake" to listOf(
            "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1546484475-7f7bd55792da?auto=format&fit=crop&w=900&q=80"
        ),
        "ubud" to listOf(
            "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1539367628448-4bc5c9d171c8?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1552733407-5d5c46c3bb3b?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1537953773345-d172ccf13cf1?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1577717903315-1691ae25ab3f?auto=format&fit=crop&w=900&q=80"
        )
    )

    private val verifiedGalleryPool: List<String> = listOf(
        "https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1539367628448-4bc5c9d171c8?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1552733407-5d5c46c3bb3b?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1573790387438-4da905039392?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1537953773345-d172ccf13cf1?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1546484475-7f7bd55792da?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1577717903315-1691ae25ab3f?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1583417319070-4a69db38a482?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1555899434-94d1368aa7af?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1506929562872-bb421503ef21?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1433086966358-54859d0ed716?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1505118380757-91f5f5632de0?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1473116763249-2faaef81ccda?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1426604966848-d7adac402bff?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1518837695005-2083093ee35b?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1499793983690-e29da59ef1c2?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1570789210967-2cac24afeb00?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1596422846543-75c6fc197f07?auto=format&fit=crop&w=900&q=80"
    )

    const val MOUNT_BROMO_URL =
        "https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80"

    const val DEFAULT_BANNER_URL =
        "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1200&q=80"

    private val brokenPhotoTokens = listOf(
        "1589309736404-2e142a2acdf4"
    )

    private fun photoIdentityKey(url: String): String =
        url.substringBefore('?').substringAfterLast('/')

    fun sanitizeImageUrl(url: String?, fallbackUrl: String? = MOUNT_BROMO_URL): String? {
        val trimmed = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return if (brokenPhotoTokens.any { trimmed.contains(it) }) fallbackUrl else trimmed
    }

    fun resolveIslandImage(island: IslandDto): String =
        sanitizeImageUrl(island.coverImageUrl, fallbackUrl = null)
            ?: islandImages[island.slug]
            ?: DEFAULT_BANNER_URL

    fun resolveProvinceBanner(province: ProvinceDto): String =
        sanitizeImageUrl(province.bannerImageUrl, fallbackUrl = null)
            ?: provinceBanners[province.slug]
            ?: DEFAULT_BANNER_URL

    fun resolveDestinationThumbnail(dest: DestinationDto): String {
        val sanitized = sanitizeImageUrl(dest.thumbnailUrl, fallbackUrl = null)
        // Borobudur previously pointed to Mount Bromo's volcano crater URL; swap to Borobudur temple stupas.
        if (dest.slug == "borobudur-temple" &&
            sanitized != null &&
            sanitized.contains("1588668214407-6ea9a6d8c272")
        ) {
            return destinationThumbs["borobudur-temple"] ?: DEFAULT_BANNER_URL
        }
        return sanitized
            ?: destinationThumbs[dest.slug]
            ?: provinceBanners[dest.provinces?.slug.orEmpty()]
            ?: DEFAULT_BANNER_URL
    }

    fun resolveDestinationCollage(
        dest: DestinationDto,
        dbImages: List<DestinationImageDto>
    ): List<DestinationImageDto> {
        val primary = resolveDestinationThumbnail(dest)
        val result = mutableListOf<DestinationImageDto>()
        val usedKeys = mutableSetOf<String>()

        fun addIfUnique(slot: Int, rawUrl: String?, idPrefix: String) {
            val safe = sanitizeImageUrl(rawUrl, fallbackUrl = null) ?: return
            val key = photoIdentityKey(safe)
            if (usedKeys.add(key)) {
                result += DestinationImageDto(
                    id = "$idPrefix-$slot",
                    destinationId = dest.id,
                    imageUrl = safe,
                    layoutSlot = slot,
                    caption = dest.name
                )
            }
        }

        // First incorporate sanitized distinct DB images ordered by layoutSlot.
        dbImages.sortedBy { it.layoutSlot }.forEach { dbImg ->
            if (result.size < 6) {
                val safeDbUrl = when {
                    dest.slug == "borobudur-temple" &&
                        dbImg.imageUrl.contains("1588668214407-6ea9a6d8c272") -> primary
                    sanitizeImageUrl(dbImg.imageUrl, fallbackUrl = null) == null &&
                        dbImg.layoutSlot == 1 -> primary
                    else -> dbImg.imageUrl
                }
                addIfUnique(result.size + 1, safeDbUrl, "db-${dbImg.id}")
            }
        }

        // Next ensure destination's curated set & primary thumbnail contribute unique entries.
        addIfUnique(result.size + 1, primary, "thumb")
        curatedGallerySets[dest.slug].orEmpty().forEach { url ->
            if (result.size < 6) {
                addIfUnique(result.size + 1, url, "curated")
            }
        }

        // Top up to 6 distinct verified gallery photos using deterministic slug rotation.
        val startOffset = (dest.slug.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }) % verifiedGalleryPool.size
        var idx = 0
        while (result.size < 6 && idx < verifiedGalleryPool.size) {
            val candidate = verifiedGalleryPool[(startOffset + idx) % verifiedGalleryPool.size]
            addIfUnique(result.size + 1, candidate, "gallery")
            idx++
        }

        return result.take(6).mapIndexed { i, item -> item.copy(layoutSlot = i + 1) }
    }

    fun resolveProvinceFoods(
        province: ProvinceDto,
        dbFoods: List<ProvinceFoodDto>
    ): List<ProvinceFoodDto> {
        if (dbFoods.isNotEmpty()) return dbFoods
        return defaultFoods.mapIndexed { index, (name, url) ->
            ProvinceFoodDto(
                id = "${province.slug}-food-$index",
                provinceId = province.id,
                name = name,
                description = "Authentic local dish from ${province.name}.",
                imageUrl = url,
                displayOrder = index + 1
            )
        }
    }

    fun resolveSearchResultImage(item: CatalogSearchResultDto): String =
        sanitizeImageUrl(item.imageUrl, fallbackUrl = null)
            ?: if (item.entityType == "province") {
                provinceBanners[item.slug] ?: DEFAULT_BANNER_URL
            } else {
                destinationThumbs[item.slug] ?: DEFAULT_BANNER_URL
            }

    fun provinceCode(name: String): String =
        name.split(" ")
            .filter { it.isNotBlank() && it.lowercase() !in setOf("of", "special", "region") }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { name.take(2).uppercase() }
}
