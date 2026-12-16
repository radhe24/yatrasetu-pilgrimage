package com.yatrasetu.app.data.seed

import com.google.firebase.Firebase
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.CabPricingConfig
import com.yatrasetu.app.domain.model.CommunityComment
import com.yatrasetu.app.domain.model.CommunityPost
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.PilgrimGuide
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreSeeder {

    suspend fun seedAll(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            AppConfig.ensureFirestorePersistence()
            val db = Firebase.firestore
            val batch = db.batch()
            var count = 0

            val now = System.currentTimeMillis()

            // 1. Temples (12 Sacred Shrines)
            temples.forEach { temple ->
                val ref = db.collection("temples").document(temple.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to temple.id,
                        "name" to temple.name,
                        "city" to temple.city,
                        "state" to temple.state,
                        "hubStation" to temple.hubStation,
                        "lat" to temple.lat,
                        "lng" to temple.lng,
                        "darshanTimings" to temple.darshanTimings,
                        "dressCode" to temple.dressCode,
                        "capacity" to temple.capacity,
                        "specialDarshanInr" to temple.specialDarshanInr,
                        "dailySlotsAvailable" to temple.dailySlotsAvailable,
                        "imageUrl" to temple.imageUrl,
                        "description" to temple.description,
                        "crowdForecast" to temple.crowdForecast
                    ),
                    SetOptions.merge()
                )
                count++
            }

            // 2. Trains
            trains.forEach { train ->
                val ref = db.collection("trains").document(train.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to train.id,
                        "trainNo" to train.trainNo,
                        "name" to train.name,
                        "fromCity" to train.fromCity,
                        "fromCode" to train.fromCode,
                        "toCity" to train.toCity,
                        "toCode" to train.toCode,
                        "depTime" to train.depTime,
                        "arrTime" to train.arrTime,
                        "duration" to train.duration,
                        "runDays" to train.runDays,
                        "fares" to train.fares,
                        "seatsLeft" to train.seatsLeft
                    ),
                    SetOptions.merge()
                )
                count++
            }

            // 3. Buses
            buses.forEach { bus ->
                val ref = db.collection("buses").document(bus.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to bus.id,
                        "operator" to bus.operator,
                        "busType" to bus.busType,
                        "fromCity" to bus.fromCity,
                        "toCity" to bus.toCity,
                        "depTime" to bus.depTime,
                        "arrTime" to bus.arrTime,
                        "durationHrs" to bus.durationHrs,
                        "fare" to bus.fare,
                        "seatsLeft" to bus.seatsLeft
                    ),
                    SetOptions.merge()
                )
                count++
            }

            // 4. Flights
            flights.forEach { flight ->
                val ref = db.collection("flights").document(flight.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to flight.id,
                        "airline" to flight.airline,
                        "flightNo" to flight.flightNo,
                        "fromCity" to flight.fromCity,
                        "fromIata" to flight.fromIata,
                        "toCity" to flight.toCity,
                        "toIata" to flight.toIata,
                        "depTime" to flight.depTime,
                        "arrTime" to flight.arrTime,
                        "durationMins" to flight.durationMins,
                        "fare" to flight.fare,
                        "stops" to flight.stops
                    ),
                    SetOptions.merge()
                )
                count++
            }

            // 5. Stays
            stays.forEach { stay ->
                val ref = db.collection("stays").document(stay.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to stay.id,
                        "templeId" to stay.templeId,
                        "city" to stay.city,
                        "name" to stay.name,
                        "category" to stay.category,
                        "distanceToTempleM" to stay.distanceToTempleM,
                        "pricePerNight" to stay.pricePerNight,
                        "pureVeg" to stay.pureVeg,
                        "seniorFriendly" to stay.seniorFriendly,
                        "rating" to stay.rating,
                        "roomsAvailable" to stay.roomsAvailable
                    ),
                    SetOptions.merge()
                )
                count++
            }

            // 6. Verified Shrine Guides
            guides.forEach { guide ->
                val ref = db.collection("guides").document(guide.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to guide.id,
                        "name" to guide.name,
                        "templeId" to guide.templeId,
                        "city" to guide.city,
                        "languages" to guide.languages,
                        "experienceYrs" to guide.experienceYrs,
                        "specialty" to guide.specialty,
                        "feeInr" to guide.feeInr,
                        "rating" to guide.rating,
                        "verified" to guide.verified
                    ),
                    SetOptions.merge()
                )
                count++
            }

            // 7. config/cab_pricing
            val cabConfig = CabPricingConfig()
            batch.set(
                db.collection("config").document("cab_pricing"),
                mapOf(
                    "hatchbackPerKm" to cabConfig.hatchbackPerKm,
                    "sedanPerKm" to cabConfig.sedanPerKm,
                    "innovaPerKm" to cabConfig.innovaPerKm,
                    "shortDriverAllowance" to cabConfig.shortDriverAllowance,
                    "longDriverAllowance" to cabConfig.longDriverAllowance
                ),
                SetOptions.merge()
            )
            count++

            // 8. Initial live_crowd/{templeId}
            initialLiveCrowd(now).forEach { (templeId, payload) ->
                batch.set(
                    db.collection("live_crowd").document(templeId),
                    payload,
                    SetOptions.merge()
                )
                count++
            }

            // 9. Starter community_posts/{postId}
            starterPosts(now).forEach { post ->
                batch.set(
                    db.collection("community_posts").document(post.postId),
                    mapOf(
                        "postId" to post.postId,
                        "uid" to post.uid,
                        "authorName" to post.authorName,
                        "templeTag" to post.templeTag,
                        "content" to post.content,
                        "likesCount" to post.likesCount,
                        "likedByUids" to post.likedByUids,
                        "comments" to post.comments.map { c ->
                            mapOf(
                                "id" to c.id,
                                "authorName" to c.authorName,
                                "text" to c.text,
                                "createdAt" to c.createdAt
                            )
                        },
                        "createdAt" to post.createdAt
                    ),
                    SetOptions.merge()
                )
                count++
            }

            batch.commit().await()

            // 10. Starter per-temple time_slots (ONLY if empty so Admin slot changes in CCTV are preserved)
            temples.forEach { temple ->
                runCatching {
                    val slotsCol = db.collection("temples").document(temple.id).collection("time_slots")
                    val snap = slotsCol.limit(1).get().await()
                    if (snap.isEmpty) {
                        val cap = temple.capacity.coerceAtLeast(100)
                        val slotBatch = db.batch()
                        listOf(
                            mapOf(
                                "id" to "slot_morning",
                                "label" to "Morning Suprabhata Darshan",
                                "startTime" to "06:00",
                                "endTime" to "09:00",
                                "capacity" to maxOf(50, (cap * 0.4).toInt()),
                                "bookedCount" to 0,
                                "checkedInCount" to 0,
                                "status" to "Open",
                                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                            ),
                            mapOf(
                                "id" to "slot_midday",
                                "label" to "Midday General Darshan",
                                "startTime" to "10:00",
                                "endTime" to "14:00",
                                "capacity" to maxOf(50, (cap * 0.5).toInt()),
                                "bookedCount" to 0,
                                "checkedInCount" to 0,
                                "status" to "Open",
                                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                            ),
                            mapOf(
                                "id" to "slot_evening",
                                "label" to "Evening Sandhya Aarti",
                                "startTime" to "17:30",
                                "endTime" to "20:30",
                                "capacity" to maxOf(50, (cap * 0.4).toInt()),
                                "bookedCount" to 0,
                                "checkedInCount" to 0,
                                "status" to "Open",
                                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                            )
                        ).forEach { s ->
                            slotBatch.set(slotsCol.document(s["id"] as String), s, SetOptions.merge())
                            count++
                        }
                        slotBatch.commit().await()
                    }
                }
            }

            count
        }
    }

    private fun initialLiveCrowd(now: Long): Map<String, Map<String, Any>> = mapOf(
        "tirupati" to mapOf(
            "temple_id" to "tirupati",
            "in_count" to 3840,
            "out_count" to 2120,
            "net_inside" to 1720,
            "capacity" to 2000,
            "wait_mins" to 112,
            "status" to "HEAVY",
            "updated_at" to now
        ),
        "golden_temple" to mapOf(
            "temple_id" to "golden_temple",
            "in_count" to 2210,
            "out_count" to 1150,
            "net_inside" to 1060,
            "capacity" to 2000,
            "wait_mins" to 42,
            "status" to "MODERATE",
            "updated_at" to now
        ),
        "vaishno_devi" to mapOf(
            "temple_id" to "vaishno_devi",
            "in_count" to 720,
            "out_count" to 380,
            "net_inside" to 340,
            "capacity" to 1600,
            "wait_mins" to 16,
            "status" to "LOW",
            "updated_at" to now
        ),
        "srikalahasti" to mapOf(
            "temple_id" to "srikalahasti",
            "in_count" to 480,
            "out_count" to 290,
            "net_inside" to 190,
            "capacity" to 900,
            "wait_mins" to 18,
            "status" to "LOW",
            "updated_at" to now
        ),
        "kanipakam" to mapOf(
            "temple_id" to "kanipakam",
            "in_count" to 310,
            "out_count" to 195,
            "net_inside" to 115,
            "capacity" to 700,
            "wait_mins" to 12,
            "status" to "LOW",
            "updated_at" to now
        ),
        "simhachalam" to mapOf(
            "temple_id" to "simhachalam",
            "in_count" to 640,
            "out_count" to 270,
            "net_inside" to 370,
            "capacity" to 800,
            "wait_mins" to 34,
            "status" to "MODERATE",
            "updated_at" to now
        ),
        "annavaram" to mapOf(
            "temple_id" to "annavaram",
            "in_count" to 420,
            "out_count" to 260,
            "net_inside" to 160,
            "capacity" to 750,
            "wait_mins" to 15,
            "status" to "LOW",
            "updated_at" to now
        ),
        "bhadrachalam" to mapOf(
            "temple_id" to "bhadrachalam",
            "in_count" to 510,
            "out_count" to 290,
            "net_inside" to 220,
            "capacity" to 900,
            "wait_mins" to 20,
            "status" to "LOW",
            "updated_at" to now
        ),
        "kashi" to mapOf(
            "temple_id" to "kashi",
            "in_count" to 3950,
            "out_count" to 2170,
            "net_inside" to 1780,
            "capacity" to 2000,
            "wait_mins" to 125,
            "status" to "HEAVY",
            "updated_at" to now
        ),
        "ayodhya" to mapOf(
            "temple_id" to "ayodhya",
            "in_count" to 2340,
            "out_count" to 1290,
            "net_inside" to 1050,
            "capacity" to 2200,
            "wait_mins" to 44,
            "status" to "MODERATE",
            "updated_at" to now
        ),
        "madurai" to mapOf(
            "temple_id" to "madurai",
            "in_count" to 1420,
            "out_count" to 810,
            "net_inside" to 610,
            "capacity" to 1600,
            "wait_mins" to 28,
            "status" to "MODERATE",
            "updated_at" to now
        ),
        "rameswaram" to mapOf(
            "temple_id" to "rameswaram",
            "in_count" to 880,
            "out_count" to 590,
            "net_inside" to 290,
            "capacity" to 1400,
            "wait_mins" to 18,
            "status" to "LOW",
            "updated_at" to now
        )
    )

    companion object {
        fun starterPosts(now: Long = System.currentTimeMillis()): List<CommunityPost> = listOf(
            CommunityPost(
                postId = "post_01",
                uid = "seed_pilgrim_1",
                authorName = "Ramesh Kumar",
                templeTag = "Tirupati",
                content = "Just completed my darshan at Tirupati! The arrangements were wonderful and the senior citizen lane moved in under 35 minutes.",
                likesCount = 15,
                likedByUids = emptyList(),
                comments = listOf(
                    CommunityComment("c_01", "Lakshmi Nair", "Om Namo Venkatesaya! Did you book the 300 INR slot?", now - 3_200_000L)
                ),
                createdAt = now - 7_200_000L
            ),
            CommunityPost(
                postId = "post_02",
                uid = "seed_pilgrim_2",
                authorName = "Priya Sharma",
                templeTag = "Golden Temple",
                content = "Visited Golden Temple early morning at 4:30 AM for Palki Sahib. Peaceful sarovar parikrama and hot langar prasad.",
                likesCount = 24,
                likedByUids = emptyList(),
                comments = listOf(
                    CommunityComment("c_02", "Harpreet Singh", "Morning Amrit Vela darshan is unforgettable.", now - 10_000_000L)
                ),
                createdAt = now - 18_000_000L
            ),
            CommunityPost(
                postId = "post_03",
                uid = "seed_pilgrim_3",
                authorName = "Srinivas Rao",
                templeTag = "Vaishno Devi",
                content = "Trekking via Tarakote Marg today — battery cars and palki counters near Ardhkuwari are running smoothly with low crowd.",
                likesCount = 19,
                likedByUids = emptyList(),
                comments = emptyList(),
                createdAt = now - 36_000_000L
            )
        )

        val guides = listOf(
            PilgrimGuide("gd_01", "Pandit Venkata Sastry", "tirupati", "Tirupati", listOf("Telugu", "English", "Hindi"), 14, "Suprabhatam & Tirumala Hill Heritage", 650, 4.9, true),
            PilgrimGuide("gd_02", "Sardar Gurdeep Singh", "golden_temple", "Amritsar", listOf("Punjabi", "Hindi", "English"), 11, "Harmandir Sahib History & Langar Seva", 500, 4.9, true),
            PilgrimGuide("gd_03", "Anil Sharma", "vaishno_devi", "Katra", listOf("Hindi", "English", "Dogri"), 9, "Bhawan Yatra & Helicopter Pad Assist", 600, 4.8, true),
            PilgrimGuide("gd_04", "Acharya Raghuveer Dixit", "kashi", "Varanasi", listOf("Hindi", "Sanskrit", "English"), 16, "Kashi Vishwanath Corridor & Ganga Aarti", 750, 4.9, true),
            PilgrimGuide("gd_05", "Meenakshi Sundaram", "madurai", "Madurai", listOf("Tamil", "English", "Hindi"), 12, "Gopuram Architecture & Sanctum Rituals", 550, 4.8, true),
            PilgrimGuide("gd_06", "K. Narasimha Murthy", "srikalahasti", "Srikalahasti", listOf("Telugu", "Tamil", "English"), 10, "Rahu-Ketu Pooja & Temple Legends", 450, 4.7, true),
            PilgrimGuide("gd_07", "Satyaprakash Mishra", "ayodhya", "Ayodhya", listOf("Hindi", "English"), 8, "Ram Janmabhoomi & Sarayu Ghat Trail", 550, 4.8, true),
            PilgrimGuide("gd_08", "Raghavendra Iyer", "rameswaram", "Rameswaram", listOf("Tamil", "Telugu", "English"), 15, "22 Sacred Wells & Agni Theertham Guide", 600, 4.9, true)
        )

        val temples = listOf(
            Temple(
                id = "tirupati",
                name = "Tirupati Temple",
                city = "Tirupati",
                state = "Andhra Pradesh",
                hubStation = "TPTY",
                lat = 13.6833,
                lng = 79.3472,
                darshanTimings = "03:00 AM – 11:30 PM",
                dressCode = "Traditional: Dhoti / Kurta for men; Saree / Salwar with Dupatta for women",
                capacity = 2000,
                specialDarshanInr = 300,
                dailySlotsAvailable = 1450,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/Tirumala_Venkateswara_temple_entrance_09062015.JPG/960px-Tirumala_Venkateswara_temple_entrance_09062015.JPG",
                description = "Sacred hilltop shrine of Lord Venkateswara atop the seven hills of Tirumala, renowned for serene Suprabhatam chants and laddoo prasadam.",
                crowdForecast = mapOf(
                    "Mon" to "MODERATE", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "MODERATE", "Fri" to "HEAVY", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "golden_temple",
                name = "Golden Temple",
                city = "Amritsar",
                state = "Punjab",
                hubStation = "ASR",
                lat = 31.6200,
                lng = 74.8765,
                darshanTimings = "24 Hours (Palki Sahib 04:00 AM & 10:00 PM)",
                dressCode = "Head covering mandatory inside complex; barefoot at sanctum walkway",
                capacity = 2000,
                specialDarshanInr = 0,
                dailySlotsAvailable = 2000,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a1/Harmandir_Sahib%2C_Amritsar%2C_India.jpg/960px-Harmandir_Sahib%2C_Amritsar%2C_India.jpg",
                description = "Sri Harmandir Sahib shimmering in the sacred Amrit Sarovar, welcoming devotees of all faiths with continuous Gurbani Kirtan and Guru Ka Langar.",
                crowdForecast = mapOf(
                    "Mon" to "MODERATE", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "MODERATE", "Fri" to "MODERATE", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "vaishno_devi",
                name = "Vaishno Devi",
                city = "Katra",
                state = "Jammu & Kashmir",
                hubStation = "SVDK",
                lat = 33.0308,
                lng = 74.9490,
                darshanTimings = "24 Hours (Aarti 06:20 AM & 07:20 PM)",
                dressCode = "Warm layered modest wear; RFID Yatra slip mandatory at Banganga checkpost",
                capacity = 1600,
                specialDarshanInr = 0,
                dailySlotsAvailable = 1400,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f2/Vaishno_devi_katra.jpg/960px-Vaishno_devi_katra.jpg",
                description = "Sacred Trikuta cave shrine of Mata Vaishno Devi accessible via scenic Banganga & Tarakote foot trails, pony, or battery car.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "MODERATE", "Fri" to "MODERATE", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "srikalahasti",
                name = "Sri Kalahasteeswara Temple",
                city = "Srikalahasti",
                state = "Andhra Pradesh",
                hubStation = "KHT",
                lat = 13.7498,
                lng = 79.6984,
                darshanTimings = "05:30 AM – 09:00 PM",
                dressCode = "Modest Indian ethnic wear; shoulders and knees covered",
                capacity = 900,
                specialDarshanInr = 200,
                dailySlotsAvailable = 620,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a1/Srikalahasti_temple_and_Ghat.jpg/960px-Srikalahasti_temple_and_Ghat.jpg",
                description = "Ancient Pancha Bhoota Stalam representing Vayu (Wind) on the banks of the Swarnamukhi river, celebrated for Rahu-Ketu poojas.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "MODERATE", "Wed" to "LOW",
                    "Thu" to "LOW", "Fri" to "MODERATE", "Sat" to "MODERATE", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "kanipakam",
                name = "Sri Varasiddhi Vinayaka Temple",
                city = "Kanipakam",
                state = "Andhra Pradesh",
                hubStation = "CTO",
                lat = 13.2797,
                lng = 79.0439,
                darshanTimings = "04:00 AM – 09:30 PM",
                dressCode = "Traditional or modest casual attire; footwear deposited outside",
                capacity = 700,
                specialDarshanInr = 150,
                dailySlotsAvailable = 480,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/98/Kanipakam_Temple_Gopuram_view.jpg/960px-Kanipakam_Temple_Gopuram_view.jpg",
                description = "Serene riverfront temple housing the Swayambhu Varasiddhi Vinayaka deity nestled peacefully amidst green Chittoor groves.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "LOW", "Fri" to "MODERATE", "Sat" to "MODERATE", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "simhachalam",
                name = "Sri Varaha Lakshmi Narasimha Temple",
                city = "Visakhapatnam",
                state = "Andhra Pradesh",
                hubStation = "VSKP",
                lat = 17.7664,
                lng = 83.2506,
                darshanTimings = "04:00 AM – 09:00 PM",
                dressCode = "Traditional ethnic wear preferred inside the sanctum",
                capacity = 800,
                specialDarshanInr = 100,
                dailySlotsAvailable = 550,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7f/Sri_Varaha_Lakshmi_Narasimha_temple%2C_Simhachalam.jpg/960px-Sri_Varaha_Lakshmi_Narasimha_temple%2C_Simhachalam.jpg",
                description = "11th-century Kalinga sandstone shrine atop Simhagiri hill where the deity remains covered in fragrant sandalwood paste year-round.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "MODERATE", "Fri" to "MODERATE", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "annavaram",
                name = "Sri Veera Venkata Satyanarayana Swamy",
                city = "Annavaram",
                state = "Andhra Pradesh",
                hubStation = "ANV",
                lat = 17.2817,
                lng = 82.4044,
                darshanTimings = "05:00 AM – 09:00 PM",
                dressCode = "Traditional attire recommended for Satyanarayana Vratam",
                capacity = 750,
                specialDarshanInr = 100,
                dailySlotsAvailable = 510,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/58/View_of_Annavaram_temple_complex.jpg/960px-View_of_Annavaram_temple_complex.jpg",
                description = "Peaceful Ratnagiri hilltop temple overlooking the Pampa river, famous for collective Satyanarayana Swamy Vratam ceremonies.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "LOW", "Fri" to "MODERATE", "Sat" to "MODERATE", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "bhadrachalam",
                name = "Sri Seetha Ramachandra Swamy Temple",
                city = "Bhadrachalam",
                state = "Telangana",
                hubStation = "BDCR",
                lat = 17.6688,
                lng = 80.8936,
                darshanTimings = "04:30 AM – 09:00 PM",
                dressCode = "Modest traditional wear; senior wheelchair access at North Gopuram",
                capacity = 900,
                specialDarshanInr = 150,
                dailySlotsAvailable = 600,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3c/Bhadrachalam_Temple_28.jpg/960px-Bhadrachalam_Temple_28.jpg",
                description = "Revered Ramayana shrine on the banks of the sacred Godavari river, bathed in devotional Ramadasu keerthanas.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "MODERATE", "Fri" to "MODERATE", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "kashi",
                name = "Shri Kashi Vishwanath Dham",
                city = "Varanasi",
                state = "Uttar Pradesh",
                hubStation = "BSB",
                lat = 25.3109,
                lng = 83.0107,
                darshanTimings = "03:00 AM – 11:00 PM",
                dressCode = "Traditional Indian attire mandatory for Sparsh Darshan; phones stored in lockers",
                capacity = 2000,
                specialDarshanInr = 300,
                dailySlotsAvailable = 950,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/ff/Shri_Kashi_Vishwanath_Temple.jpg/960px-Shri_Kashi_Vishwanath_Temple.jpg",
                description = "Timeless Jyotirlinga overlooking the Ganga ghats and newly restored Kashi Vishwanath Corridor.",
                crowdForecast = mapOf(
                    "Mon" to "HEAVY", "Tue" to "MODERATE", "Wed" to "MODERATE",
                    "Thu" to "MODERATE", "Fri" to "HEAVY", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "ayodhya",
                name = "Shri Ram Janmabhoomi Mandir",
                city = "Ayodhya",
                state = "Uttar Pradesh",
                hubStation = "AY",
                lat = 26.7956,
                lng = 82.1944,
                darshanTimings = "06:30 AM – 10:00 PM",
                dressCode = "Modest attire; complimentary e-buggy & wheelchairs for senior pilgrims",
                capacity = 2200,
                specialDarshanInr = 0,
                dailySlotsAvailable = 1800,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c4/Shri_Ram_Janambhoomi_Mandir%2C_Ayodhya.jpg/960px-Shri_Ram_Janambhoomi_Mandir%2C_Ayodhya.jpg",
                description = "Carved pink Bansi Paharpur sandstone Nagara shrine on the Sarayu riverfront with tranquil pilgrim walkways.",
                crowdForecast = mapOf(
                    "Mon" to "MODERATE", "Tue" to "MODERATE", "Wed" to "LOW",
                    "Thu" to "LOW", "Fri" to "MODERATE", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "madurai",
                name = "Meenakshi Amman Temple",
                city = "Madurai",
                state = "Tamil Nadu",
                hubStation = "MDU",
                lat = 9.9195,
                lng = 78.1193,
                darshanTimings = "05:00 AM – 12:30 PM, 04:00 PM – 09:30 PM",
                dressCode = "Traditional Indian attire recommended; footwear deposited at East Tower",
                capacity = 1600,
                specialDarshanInr = 100,
                dailySlotsAvailable = 900,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e8/Madurai_Meenakshi_Amman_Temple.jpg/960px-Madurai_Meenakshi_Amman_Temple.jpg",
                description = "Iconic Dravidian temple complex with towering sculpted gopurams and the sacred Golden Lotus Tank in the heart of Madurai.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "MODERATE", "Fri" to "HEAVY", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            ),
            Temple(
                id = "rameswaram",
                name = "Ramanathaswamy Temple",
                city = "Rameswaram",
                state = "Tamil Nadu",
                hubStation = "RMM",
                lat = 9.2881,
                lng = 79.3174,
                darshanTimings = "05:00 AM – 01:00 PM, 03:00 PM – 09:00 PM",
                dressCode = "Dry traditional attire after Agni Theertham & 22-well sacred bath",
                capacity = 1400,
                specialDarshanInr = 200,
                dailySlotsAvailable = 850,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9f/Ramanathaswamy_Temple_01.jpg/960px-Ramanathaswamy_Temple_01.jpg",
                description = "Revered Jyotirlinga and Char Dham shrine celebrated for the world's longest pillared temple corridors and sacred theerthams.",
                crowdForecast = mapOf(
                    "Mon" to "LOW", "Tue" to "LOW", "Wed" to "LOW",
                    "Thu" to "LOW", "Fri" to "MODERATE", "Sat" to "HEAVY", "Sun" to "HEAVY"
                )
            )
        )

        val trains = listOf(
            Train("tr_17488", "17488", "Tirumala Express", "Visakhapatnam", "VSKP", "Tirupati", "TPTY", "14:00", "04:45", "14h 45m", listOf("Daily"), mapOf("SL" to 425, "3A" to 1140, "2A" to 1620), mapOf("SL" to 44, "3A" to 19, "2A" to 8)),
            Train("tr_17487", "17487", "Tirumala Express", "Tirupati", "TPTY", "Visakhapatnam", "VSKP", "20:30", "11:10", "14h 40m", listOf("Daily"), mapOf("SL" to 425, "3A" to 1140, "2A" to 1620), mapOf("SL" to 52, "3A" to 24, "2A" to 11)),
            Train("tr_12734", "12734", "Narayanadri SF Express", "Hyderabad", "SC", "Tirupati", "TPTY", "18:25", "06:10", "11h 45m", listOf("Daily"), mapOf("SL" to 385, "3A" to 1020, "2A" to 1460), mapOf("SL" to 36, "3A" to 14, "2A" to 6)),
            Train("tr_12797", "12797", "Venkatadri SF Express", "Hyderabad", "KCG", "Tirupati", "TPTY", "20:05", "07:20", "11h 15m", listOf("Daily"), mapOf("SL" to 380, "3A" to 1010, "2A" to 1440), mapOf("SL" to 29, "3A" to 16, "2A" to 7)),
            Train("tr_16053", "16053", "Chennai–Tirupati Express", "Chennai", "MAS", "Tirupati", "TPTY", "14:15", "17:40", "3h 25m", listOf("Daily"), mapOf("SL" to 160, "3A" to 505, "2A" to 710), mapOf("SL" to 74, "3A" to 32, "2A" to 15)),
            Train("tr_16203", "16203", "Garudadri Express", "Chennai", "MAS", "Tirupati", "TPTY", "16:35", "20:10", "3h 35m", listOf("Daily"), mapOf("SL" to 165, "3A" to 510, "2A" to 715), mapOf("SL" to 61, "3A" to 28, "2A" to 12)),
            Train("tr_12765", "12765", "Tirupati–Amravati Express", "Tirupati", "TPTY", "Srikalahasti", "KHT", "15:40", "16:22", "0h 42m", listOf("Tue", "Sat"), mapOf("SL" to 145, "3A" to 495, "2A" to 705), mapOf("SL" to 80, "3A" to 36, "2A" to 18)),
            Train("tr_17250", "17250", "Machilipatnam Express", "Visakhapatnam", "VSKP", "Annavaram", "ANV", "17:10", "19:08", "1h 58m", listOf("Daily"), mapOf("SL" to 150, "3A" to 505, "2A" to 710), mapOf("SL" to 65, "3A" to 21, "2A" to 9)),
            Train("tr_12727", "12727", "Godavari SF Express", "Visakhapatnam", "VSKP", "Annavaram", "ANV", "17:20", "19:02", "1h 42m", listOf("Daily"), mapOf("SL" to 175, "3A" to 555, "2A" to 760), mapOf("SL" to 40, "3A" to 18, "2A" to 7)),
            Train("tr_12728", "12728", "Godavari SF Express", "Hyderabad", "HYB", "Annavaram", "ANV", "17:15", "03:45", "10h 30m", listOf("Daily"), mapOf("SL" to 355, "3A" to 950, "2A" to 1365), mapOf("SL" to 33, "3A" to 15, "2A" to 5)),
            Train("tr_17014", "17014", "Bhadrachalam Road Express", "Hyderabad", "SC", "Bhadrachalam", "BDCR", "21:45", "05:30", "7h 45m", listOf("Daily"), mapOf("SL" to 235, "3A" to 640, "2A" to 920), mapOf("SL" to 49, "3A" to 22, "2A" to 10)),
            Train("tr_12739", "12739", "Garibrath Express", "Visakhapatnam", "VSKP", "Hyderabad", "SC", "20:40", "08:15", "11h 35m", listOf("Daily"), mapOf("SL" to 370, "3A" to 790, "2A" to 1180), mapOf("SL" to 38, "3A" to 29, "2A" to 11)),
            Train("tr_22436", "22436", "Vande Bharat Express", "New Delhi", "NDLS", "Varanasi", "BSB", "06:00", "14:00", "8h 00m", listOf("Mon", "Tue", "Wed", "Fri", "Sat", "Sun"), mapOf("SL" to 850, "3A" to 1750, "2A" to 2850), mapOf("SL" to 32, "3A" to 26, "2A" to 9)),
            Train("tr_12560", "12560", "Shiv Ganga SF Express", "New Delhi", "NDLS", "Varanasi", "BSB", "20:05", "06:25", "10h 20m", listOf("Daily"), mapOf("SL" to 440, "3A" to 1175, "2A" to 1665), mapOf("SL" to 41, "3A" to 17, "2A" to 8)),
            Train("tr_22426", "22426", "Ayodhya Vande Bharat", "New Delhi", "ANVT", "Ayodhya", "AY", "06:10", "14:30", "8h 20m", listOf("Mon", "Tue", "Thu", "Fri", "Sat", "Sun"), mapOf("SL" to 820, "3A" to 1625, "2A" to 2690), mapOf("SL" to 46, "3A" to 31, "2A" to 12)),
            Train("tr_12014", "12014", "Amritsar Shatabdi", "New Delhi", "NDLS", "Amritsar", "ASR", "16:30", "22:35", "6h 05m", listOf("Daily"), mapOf("SL" to 720, "3A" to 1450, "2A" to 2190), mapOf("SL" to 48, "3A" to 25, "2A" to 11)),
            Train("tr_12445", "12445", "Uttar Sampark Kranti", "New Delhi", "NDLS", "Katra", "SVDK", "20:50", "08:00", "11h 10m", listOf("Daily"), mapOf("SL" to 410, "3A" to 1090, "2A" to 1560), mapOf("SL" to 40, "3A" to 22, "2A" to 9)),
            Train("tr_14231", "14231", "Manwar Sangam Express", "Varanasi", "BSB", "Ayodhya", "AY", "05:30", "09:45", "4h 15m", listOf("Daily"), mapOf("SL" to 175, "3A" to 515, "2A" to 730), mapOf("SL" to 67, "3A" to 34, "2A" to 14)),
            Train("tr_15017", "15017", "Kashi Express", "Mumbai", "LTT", "Varanasi", "BSB", "06:35", "12:15", "29h 40m", listOf("Daily"), mapOf("SL" to 645, "3A" to 1695, "2A" to 2450), mapOf("SL" to 53, "3A" to 19, "2A" to 7)),
            Train("tr_12296", "12296", "Sanghamitra SF Express", "Bengaluru", "SMVB", "Varanasi", "BSB", "09:15", "07:45", "46h 30m", listOf("Daily"), mapOf("SL" to 890, "3A" to 2290, "2A" to 3320), mapOf("SL" to 27, "3A" to 12, "2A" to 4))
        )

        val buses = listOf(
            Bus("bus_01", "APSRTC Garuda Plus", "AC Volvo Multi-Axle", "Visakhapatnam", "Tirupati", "17:30", "07:15", 13.75, 1380, 18),
            Bus("bus_02", "APSRTC Super Luxury", "Non-AC Pushback", "Visakhapatnam", "Tirupati", "16:15", "06:45", 14.5, 890, 26),
            Bus("bus_03", "APSRTC Sapthagiri Express", "AC Seater", "Tirupati", "Srikalahasti", "07:00", "08:05", 1.1, 95, 34),
            Bus("bus_04", "APSRTC Pallevelugu", "Express", "Tirupati", "Kanipakam", "08:15", "10:15", 2.0, 120, 38),
            Bus("bus_05", "TSRTC Rajdhani", "AC Semi-Sleeper", "Hyderabad", "Tirupati", "19:00", "06:30", 11.5, 1150, 19),
            Bus("bus_06", "Orange Tours Pilgrim", "AC Sleeper", "Hyderabad", "Tirupati", "20:30", "07:30", 11.0, 1290, 14),
            Bus("bus_07", "TSRTC Super Luxury", "Non-AC Pushback", "Hyderabad", "Bhadrachalam", "21:15", "05:15", 8.0, 560, 24),
            Bus("bus_08", "APSRTC Ultra Deluxe", "Non-AC Pushback", "Visakhapatnam", "Annavaram", "06:30", "09:15", 2.75, 240, 29),
            Bus("bus_09", "Morning Star Travels", "AC Sleeper", "Bengaluru", "Tirupati", "22:00", "04:30", 6.5, 780, 16),
            Bus("bus_10", "APSRTC Amaravati", "AC Seater", "Chennai", "Tirupati", "06:00", "09:45", 3.75, 380, 27),
            Bus("bus_11", "UPSRTC Janrath", "AC Seater 2x2", "Varanasi", "Ayodhya", "06:30", "11:15", 4.75, 420, 31),
            Bus("bus_12", "PUNBUS Volvo Express", "AC Volvo", "New Delhi", "Amritsar", "07:00", "14:45", 7.75, 980, 20)
        )

        val flights = listOf(
            Flight("flt_01", "IndiGo", "6E-7214", "Visakhapatnam", "VTZ", "Tirupati", "TIR", "08:25", "09:55", 90, 4290, 0),
            Flight("flt_02", "IndiGo", "6E-7142", "Hyderabad", "HYD", "Tirupati", "TIR", "07:10", "08:30", 80, 3650, 0),
            Flight("flt_03", "Air India Express", "IX-1842", "Hyderabad", "HYD", "Tirupati", "TIR", "18:45", "20:05", 80, 3490, 0),
            Flight("flt_04", "IndiGo", "6E-7308", "Bengaluru", "BLR", "Tirupati", "TIR", "10:15", "11:20", 65, 3190, 0),
            Flight("flt_05", "IndiGo", "6E-2318", "New Delhi", "DEL", "Varanasi", "VNS", "07:35", "09:05", 90, 4580, 0),
            Flight("flt_06", "Akasa Air", "QP-1421", "New Delhi", "DEL", "Varanasi", "VNS", "16:20", "17:45", 85, 4190, 0),
            Flight("flt_07", "Air India Express", "IX-1590", "New Delhi", "DEL", "Ayodhya", "AYJ", "09:10", "10:35", 85, 4390, 0),
            Flight("flt_08", "IndiGo", "6E-2104", "New Delhi", "DEL", "Amritsar", "ATQ", "07:50", "09:05", 75, 3490, 0),
            Flight("flt_09", "IndiGo", "6E-6423", "Hyderabad", "HYD", "Varanasi", "VNS", "11:05", "13:05", 120, 5290, 0),
            Flight("flt_10", "IndiGo", "6E-5112", "New Delhi", "DEL", "Jammu / Katra", "IXJ", "09:30", "10:55", 85, 3890, 0)
        )

        val stays = listOf(
            // Tirupati
            Stay("sty_tpty_1", "tirupati", "Tirupati", "TTD Srinivasam Pilgrim Complex", "DHARAMSHALA", 350, 450, true, true, 4.7, 42),
            Stay("sty_tpty_2", "tirupati", "Tirupati", "Sree Vari Nivas Heritage Stay", "BUDGET_HOTEL", 780, 1650, true, true, 4.5, 14),
            // Golden Temple
            Stay("sty_asr_1", "golden_temple", "Amritsar", "Sri Guru Ram Das Niwas", "DHARAMSHALA", 180, 350, true, true, 4.8, 50),
            Stay("sty_asr_2", "golden_temple", "Amritsar", "Sarovar Heritage Pilgrim Inn", "BUDGET_HOTEL", 450, 1450, true, true, 4.6, 16),
            // Vaishno Devi
            Stay("sty_kat_1", "vaishno_devi", "Katra", "Shrine Board Niharika Bhawan", "DHARAMSHALA", 250, 500, true, true, 4.8, 35),
            Stay("sty_kat_2", "vaishno_devi", "Katra", "Trikuta Hills Pilgrim Stay", "BUDGET_HOTEL", 600, 1550, true, true, 4.5, 18),
            // Srikalahasti
            Stay("sty_kht_1", "srikalahasti", "Srikalahasti", "Devasthanam Annadanam & Sadan", "DHARAMSHALA", 220, 400, true, true, 4.5, 24),
            Stay("sty_kht_2", "srikalahasti", "Srikalahasti", "Swarnamukhi Pilgrim Residency", "BUDGET_HOTEL", 620, 1350, true, true, 4.3, 12),
            // Kanipakam
            Stay("sty_knp_1", "kanipakam", "Kanipakam", "Varasiddhi Trust Yatri Nivas", "DHARAMSHALA", 280, 400, true, true, 4.6, 20),
            Stay("sty_knp_2", "kanipakam", "Kanipakam", "Vinayaka Courtyard Lodge", "BUDGET_HOTEL", 550, 1200, true, true, 4.2, 9),
            // Simhachalam
            Stay("sty_sim_1", "simhachalam", "Visakhapatnam", "Simhagiri Devasthanam Choultry", "DHARAMSHALA", 240, 450, true, true, 4.6, 22),
            Stay("sty_sim_2", "simhachalam", "Visakhapatnam", "Narasimha Foothills Stay", "BUDGET_HOTEL", 850, 1490, true, true, 4.4, 13),
            // Annavaram
            Stay("sty_anv_1", "annavaram", "Annavaram", "Ratnagiri Satya Sadan Trust", "DHARAMSHALA", 200, 420, true, true, 4.6, 28),
            Stay("sty_anv_2", "annavaram", "Annavaram", "Pampa Riverview Residency", "BUDGET_HOTEL", 750, 1390, true, true, 4.3, 10),
            // Bhadrachalam
            Stay("sty_bdc_1", "bhadrachalam", "Bhadrachalam", "Sri Sitarama Devasthanam Sadan", "DHARAMSHALA", 260, 450, true, true, 4.7, 30),
            Stay("sty_bdc_2", "bhadrachalam", "Bhadrachalam", "Godavari Ghat Heritage Inn", "BUDGET_HOTEL", 690, 1450, true, true, 4.4, 11),
            // Kashi
            Stay("sty_bsb_1", "kashi", "Varanasi", "Kashi Annapurna Bhakta Nivas", "DHARAMSHALA", 320, 600, true, true, 4.7, 19),
            Stay("sty_bsb_2", "kashi", "Varanasi", "Dashashwamedh Quiet Courtyard", "BUDGET_HOTEL", 680, 2150, true, true, 4.5, 9),
            // Ayodhya
            Stay("sty_ay_1", "ayodhya", "Ayodhya", "Janaki Bhawan Pilgrim Dharamshala", "DHARAMSHALA", 380, 650, true, true, 4.8, 36),
            Stay("sty_ay_2", "ayodhya", "Ayodhya", "Sarayu Ghat Serenity Hotel", "BUDGET_HOTEL", 920, 2100, true, true, 4.6, 15),
            // Madurai
            Stay("sty_mdu_1", "madurai", "Madurai", "Meenakshi Devasthanam Yatri Sadan", "DHARAMSHALA", 290, 480, true, true, 4.6, 26),
            Stay("sty_mdu_2", "madurai", "Madurai", "Vaigai Heritage Pure-Veg Inn", "BUDGET_HOTEL", 740, 1550, true, true, 4.5, 14),
            // Rameswaram
            Stay("sty_rmm_1", "rameswaram", "Rameswaram", "Agni Theertham Trust Bhavan", "DHARAMSHALA", 250, 450, true, true, 4.7, 30),
            Stay("sty_rmm_2", "rameswaram", "Rameswaram", "Setu Sea-Breeze Pilgrim Stay", "BUDGET_HOTEL", 680, 1600, true, true, 4.5, 12)
        )
    }
}
