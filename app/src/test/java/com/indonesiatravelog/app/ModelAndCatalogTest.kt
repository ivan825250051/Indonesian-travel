package com.indonesiatravelog.app

import com.indonesiatravelog.app.data.CatalogSearchResultDto
import com.indonesiatravelog.app.data.CuratedMediaCatalog
import com.indonesiatravelog.app.data.CuratedProvinceCatalog
import com.indonesiatravelog.app.data.DateFormatUtils
import com.indonesiatravelog.app.data.DestinationDto
import com.indonesiatravelog.app.data.DestinationImageDto
import com.indonesiatravelog.app.data.ErrorFormatter
import com.indonesiatravelog.app.data.IslandDto
import com.indonesiatravelog.app.data.NestedProvinceRef
import com.indonesiatravelog.app.data.ProfileUpdateDto
import com.indonesiatravelog.app.data.ProvinceDto
import com.indonesiatravelog.app.data.ReviewDto
import com.indonesiatravelog.app.data.SupabaseModule
import com.indonesiatravelog.app.data.ThemeMode
import com.indonesiatravelog.app.data.TripDto
import com.indonesiatravelog.app.data.TripStatusHelper
import com.indonesiatravelog.app.data.TripTab
import com.indonesiatravelog.app.ui.HybridSearchHelper
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelAndCatalogTest {

    @Test
    fun tripStatusMapsCorrectlyToActivityTabsAndStages() {
        assertEquals(5, TripStatusHelper.ongoingStatuses.size)
        TripStatusHelper.ongoingStatuses.forEach { status ->
            assertEquals(TripTab.ONGOING, TripStatusHelper.tabForStatus(status))
        }
        assertEquals(TripTab.SCHEDULED, TripStatusHelper.tabForStatus("scheduled"))
        assertEquals(TripTab.HISTORY, TripStatusHelper.tabForStatus("completed"))
        assertEquals(TripTab.HISTORY, TripStatusHelper.tabForStatus("cancelled"))

        assertEquals("Waiting for payment", TripStatusHelper.statusLabel("waiting_for_payment"))
        assertEquals("At the inn", TripStatusHelper.statusLabel("at_the_inn"))
        assertEquals("processing", TripStatusHelper.nextOngoingStatus("waiting_for_payment"))
        assertEquals("completed", TripStatusHelper.nextOngoingStatus("at_the_inn"))
        assertNull(TripStatusHelper.nextOngoingStatus("completed"))
    }

    @Test
    fun supabaseJsonDeserializesDestinationReviewAndTripAndOmitsNulls() {
        val patchJson = SupabaseModule.json.encodeToString(ProfileUpdateDto(darkMode = false))
        assertEquals("{\"dark_mode\":false}", patchJson)
        assertFalse(patchJson.contains("full_name"))

        val destJson = """
            {
              "id": "d1",
              "province_id": "p1",
              "slug": "borobudur-temple",
              "name": "Borobudur Temple",
              "city_or_regency": "Magelang",
              "region_label": "Central Java",
              "base_price_usd": 250.0,
              "is_popular": true,
              "popular_order": 1,
              "rating_avg": 4.9,
              "reviews_count": 23,
              "provinces": { "id": "p1", "name": "Central Java", "slug": "central-java" }
            }
        """.trimIndent()
        val dest = SupabaseModule.json.decodeFromString<DestinationDto>(destJson)
        assertEquals("Borobudur Temple", dest.name)
        assertEquals("Central Java", dest.displayRegion())
        assertEquals(250.0, dest.basePriceUsd, 0.001)

        val reviewJson = """
            {
              "id": "r1",
              "destination_id": "d1",
              "user_id": "u1",
              "rating": 5,
              "comment": "Amazing sunrise!",
              "highlights": ["Beauty", "Cleanliness"],
              "likes_count": 12,
              "profiles": { "id": "u1", "full_name": "Nobi Nobita", "reviews_count": 23 }
            }
        """.trimIndent()
        val review = SupabaseModule.json.decodeFromString<ReviewDto>(reviewJson)
        assertEquals(listOf("Beauty", "Cleanliness"), review.highlights)
        assertEquals("Nobi Nobita", review.profiles?.fullName)

        val tripJson = """
            {
              "id": "t1",
              "user_id": "u1",
              "destination_id": "d1",
              "status": "at_the_inn",
              "booked_date": "2024-11-13",
              "guests_count": 2,
              "total_price": 500.0,
              "currency": "USD"
            }
        """.trimIndent()
        val trip = SupabaseModule.json.decodeFromString<TripDto>(tripJson)
        assertEquals(TripTab.ONGOING, TripStatusHelper.tabForStatus(trip.status))
        assertEquals("Nov, 13 2024", DateFormatUtils.formatFigmaDate(trip.bookedDate))
        assertEquals("$500", DateFormatUtils.formatPrice(trip.totalPrice, trip.currency))
    }

    @Test
    fun errorFormatterStripsUrlsAndJwtHeaders() {
        val rawPgrst = """
            Could not embed because more than one relationship was found for 'reviews' and 'profiles' (PGRST201)
            URL: https://ckpxkmrkjtmlscoijdmw.supabase.co/rest/v1/reviews?select=*
            Headers: [Authorization=[Bearer eyJhbGciOiJIUzI1NiJ9.secret]]
        """.trimIndent()
        val cleanPgrst = ErrorFormatter.cleanMessage(rawPgrst)
        assertFalse(cleanPgrst.contains("https://"))
        assertFalse(cleanPgrst.contains("Bearer"))
        assertEquals("Gagal memuat relasi data dari server.", cleanPgrst)

        val rawNotNull = "null value in column \"full_name\" of relation \"profiles\" violates not-null constraint\nURL: https://example.com"
        assertEquals("Data wajib profil belum lengkap.", ErrorFormatter.cleanMessage(rawNotNull))
    }

    @Test
    fun hybridSearchMatchesMultiWordQueriesAndFallbacks() {
        val jakarta = ProvinceDto(id = "p1", islandId = "i1", slug = "dki-jakarta", name = "DKI Jakarta")
        val monas = DestinationDto(
            id = "d1",
            provinceId = "p1",
            slug = "national-monument-monas",
            name = "National Monument (Monas)",
            cityOrRegency = "Jakarta Pusat",
            regionLabel = "DKI Jakarta",
            provinces = NestedProvinceRef(id = "p1", name = "DKI Jakarta", slug = "dki-jakarta")
        )
        val bromo = DestinationDto(
            id = "d2",
            provinceId = "p2",
            slug = "mount-bromo",
            name = "Mount Bromo",
            regionLabel = "East Java"
        )

        val jakartaHits = HybridSearchHelper.mergeResults(
            query = "Destination in Jakarta",
            remoteResults = emptyList(),
            provinces = listOf(jakarta),
            destinations = listOf(monas, bromo)
        )
        assertTrue(jakartaHits.any { it.title == "National Monument (Monas)" })
        assertTrue(jakartaHits.any { it.title == "DKI Jakarta" })

        val mountHits = HybridSearchHelper.mergeResults(
            query = "Mount",
            remoteResults = emptyList(),
            provinces = listOf(jakarta),
            destinations = listOf(monas, bromo)
        )
        assertEquals(1, mountHits.size)
        assertEquals("Mount Bromo", mountHits.first().title)
        assertEquals(ThemeMode.SYSTEM, ThemeMode.valueOf("SYSTEM"))
    }

    @Test
    fun curatedCatalogResolvesFallbacksForIslandsProvincesAndCollages() {
        val island = IslandDto(id = "i1", slug = "java-island", name = "Java Island")
        assertTrue(CuratedMediaCatalog.resolveIslandImage(island).startsWith("https://"))

        val province = ProvinceDto(id = "p1", islandId = "i1", slug = "dki-jakarta", name = "DKI Jakarta")
        assertTrue(CuratedMediaCatalog.resolveProvinceBanner(province).startsWith("https://"))
        assertEquals(4, CuratedMediaCatalog.resolveProvinceFoods(province, emptyList()).size)
        assertEquals("DJ", CuratedMediaCatalog.provinceCode(province.name))

        val dest = DestinationDto(id = "d1", provinceId = "p1", slug = "king-ampat", name = "King Ampat")
        val collage = CuratedMediaCatalog.resolveDestinationCollage(dest, emptyList())
        assertEquals(6, collage.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), collage.map { it.layoutSlot })
        assertEquals(6, collage.map { it.imageUrl.substringBefore('?') }.distinct().size)

        val customDest = DestinationDto(id = "d2", provinceId = "p2", slug = "pahawang-way-kambas", name = "Pahawang")
        val customCollage = CuratedMediaCatalog.resolveDestinationCollage(customDest, emptyList())
        assertEquals(6, customCollage.size)
        assertEquals(6, customCollage.map { it.imageUrl.substringBefore('?') }.distinct().size)

        val searchProvince = CatalogSearchResultDto(
            entityType = "province",
            id = "p1",
            slug = "bali",
            title = "Bali",
            subtitle = "Nusa Islands",
            imageUrl = null
        )
        assertTrue(CuratedMediaCatalog.resolveSearchResultImage(searchProvince).startsWith("https://"))
    }

    @Test
    fun allProvincesHaveOfficialPngLogosAndThreeParagraphAboutText() {
        assertEquals(38, CuratedProvinceCatalog.coatOfArmsUrls.size)
        assertEquals(38, CuratedProvinceCatalog.aboutBySlug.size)

        CuratedProvinceCatalog.coatOfArmsUrls.keys.forEach { slug ->
            assertTrue("Missing drawable emblem for $slug", CuratedProvinceCatalog.emblemDrawableRes(slug) != null)
            val about = CuratedProvinceCatalog.aboutBySlug[slug].orEmpty()
            assertEquals("Expected 3 paragraphs for $slug", 3, about.split("\n\n").size)
        }

        val jakartaFromOldSeed = ProvinceDto(
            id = "p-jkt",
            islandId = "i-java",
            slug = "dki-jakarta",
            name = "DKI Jakarta",
            about = "Short 1-sentence old seed description."
        )
        val resolvedAbout = CuratedProvinceCatalog.resolveProvinceAbout(jakartaFromOldSeed)
        assertEquals(3, resolvedAbout.split("\n\n").size)
        assertTrue(resolvedAbout.contains("The Betawi tribe is the original tribe of Jakarta"))
    }

    @Test
    fun borobudurResolvesDistinctThumbnailFromMountBromo() {
        val bromo = DestinationDto(id = "d1", provinceId = "p1", slug = "mount-bromo", name = "Mount Bromo")
        val borobudurWithOldBromoThumb = DestinationDto(
            id = "d2",
            provinceId = "p2",
            slug = "borobudur-temple",
            name = "Borobudur Temple",
            thumbnailUrl = CuratedMediaCatalog.MOUNT_BROMO_URL
        )
        val bromoUrl = CuratedMediaCatalog.resolveDestinationThumbnail(bromo)
        val borobudurUrl = CuratedMediaCatalog.resolveDestinationThumbnail(borobudurWithOldBromoThumb)
        assertFalse(bromoUrl.substringBefore('?') == borobudurUrl.substringBefore('?'))
    }

    @Test
    fun brokenUnsplashUrlsFromDatabaseAreSanitizedCleanly() {
        val brokenUrl = "https://images.unsplash.com/photo-1589309736404-2e142a2acdf4?auto=format&fit=crop&w=900&q=80"

        assertNull(CuratedMediaCatalog.sanitizeImageUrl("   "))
        assertEquals(CuratedMediaCatalog.MOUNT_BROMO_URL, CuratedMediaCatalog.sanitizeImageUrl(brokenUrl))

        val eastJava = ProvinceDto(
            id = "p-ej",
            islandId = "i-java",
            slug = "east-java",
            name = "East Java",
            bannerImageUrl = brokenUrl
        )
        val ejBanner = CuratedMediaCatalog.resolveProvinceBanner(eastJava)
        assertTrue(ejBanner.startsWith("https://"))
        assertFalse(ejBanner.contains("1589309736404-2e142a2acdf4"))

        val bromo = DestinationDto(
            id = "d-bromo",
            provinceId = "p-ej",
            slug = "mount-bromo",
            name = "Mount Bromo",
            thumbnailUrl = brokenUrl
        )
        val ijen = DestinationDto(
            id = "d-ijen",
            provinceId = "p-ej",
            slug = "ijen-crater",
            name = "Ijen Crater Blue Fire",
            thumbnailUrl = brokenUrl
        )
        val bromoThumb = CuratedMediaCatalog.resolveDestinationThumbnail(bromo)
        val ijenThumb = CuratedMediaCatalog.resolveDestinationThumbnail(ijen)
        assertEquals(CuratedMediaCatalog.MOUNT_BROMO_URL, bromoThumb)
        assertFalse(ijenThumb.contains("1589309736404-2e142a2acdf4"))

        val dbImages = listOf(
            DestinationImageDto(id = "img1", destinationId = "d-bromo", imageUrl = brokenUrl, layoutSlot = 1),
            DestinationImageDto(id = "img2", destinationId = "d-bromo", imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=800&q=80", layoutSlot = 2),
            DestinationImageDto(id = "img3", destinationId = "d-bromo", imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80", layoutSlot = 3)
        )
        val fixedCollage = CuratedMediaCatalog.resolveDestinationCollage(bromo, dbImages)
        assertEquals(6, fixedCollage.size)
        assertFalse(fixedCollage[0].imageUrl.contains("1589309736404-2e142a2acdf4"))
        assertEquals(CuratedMediaCatalog.MOUNT_BROMO_URL, fixedCollage[0].imageUrl)
        assertEquals(6, fixedCollage.map { it.imageUrl.substringBefore('?') }.distinct().size)

        val searchBromo = CatalogSearchResultDto(
            entityType = "destination",
            id = "d-bromo",
            slug = "mount-bromo",
            title = "Mount Bromo",
            subtitle = "East Java",
            imageUrl = brokenUrl
        )
        assertEquals(CuratedMediaCatalog.MOUNT_BROMO_URL, CuratedMediaCatalog.resolveSearchResultImage(searchBromo))
    }
}
