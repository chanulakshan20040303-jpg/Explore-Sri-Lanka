package com.example.data.model

import com.example.R

data class Destination(
    val id: String,
    val name: String,
    val category: String, // Beach, Mountain, Waterfall, Historical, Wildlife
    val description: String,
    val history: String,
    val bestTime: String,
    val weather: String, // e.g. "Sunny, 28°C", "Rainy, 22°C"
    val suitabilityScore: Int, // 1 to 100
    val hours: String,
    val ticketPrice: String,
    val lat: Double,
    val lng: Double,
    val imageResUrl: String,
    val hotels: List<String>, // Names of nearby hotels
    val restaurants: List<String>, // Names of nearby restaurants
    val tips: List<String>,
    val rating: Float,
    val reviewsCount: Int
)

data class Hotel(
    val id: String,
    val name: String,
    val category: String, // Luxury, Budget, Villa, Resort, Boutique
    val rating: Float,
    val reviewsCount: Int,
    val pricePerNight: String,
    val imageUrl: String,
    val amenities: List<String>,
    val bookingLink: String,
    val description: String
)

data class Restaurant(
    val id: String,
    val name: String,
    val category: String, // Sri Lankan, Seafood, Cafe, Fine Dining, Street Food
    val rating: Float,
    val reviewsCount: Int,
    val priceRange: String, // e.g. "$$", "$$$"
    val imageUrl: String,
    val menuItems: List<String>,
    val locationDescription: String
)

object SriLankaDatabase {

    val destinations = listOf(
        // Beaches
        Destination(
            id = "mirissa",
            name = "Mirissa Beach",
            category = "Beaches",
            description = "Mirissa is famous for its whale watching, gorgeous sandy beaches, and vibrant nightlife. It is a crescent-shaped beach offering coconut palms and epic sunset points.",
            history = "Historically a quiet fishing harbor, Mirissa gained global fame in the late 2000s when blue whale migrations were discovered just off its coast.",
            bestTime = "November to April",
            weather = "Sunny, 29°C",
            suitabilityScore = 95,
            hours = "Open 24/7",
            ticketPrice = "Free Entry (Whale watching: $35)",
            lat = 5.9482,
            lng = 80.4578,
            imageResUrl = "https://images.unsplash.com/photo-1544735716-392fe2489ffa?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("cape_weligama", "mirissa_breeze"),
            restaurants = listOf("fisherman_wharf", "mirissa_seafood"),
            tips = listOf("Visit Coconut Tree Hill early in the morning for sunrise photos.", "Take a evening stroll or sit at a beachside shack.", "Keep plastic off the beach; conservation rules are strict."),
            rating = 4.8f,
            reviewsCount = 1420
        ),
        Destination(
            id = "unawatuna",
            name = "Unawatuna Beach",
            category = "Beaches",
            description = "A banana-shaped golden sand beach protected by a coral reef. Excellent for swimming, snorkeling, and exploring colonial vibes near Galle.",
            history = "Mentioned in the Ramayana epic as the place where Hanuman dropped part of the Himalayan mountain, hence the rich local bio-medicinal herbs.",
            bestTime = "October to April",
            weather = "Tropical breeze, 28°C",
            suitabilityScore = 90,
            hours = "Open 24/7",
            ticketPrice = "Free Entry",
            lat = 6.0174,
            lng = 80.2489,
            imageResUrl = "https://images.unsplash.com/photo-1589979482837-e74c2ebd2fe4?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("jetwing_lighthouse", "hikka_view"),
            restaurants = listOf("grind_galle", "hikka_crab"),
            tips = listOf("Climb up to the Japanese Peace Pagoda at the West end.", "Snorkel around Jungle Beach.", "Rent a buggy or scooter for colonial Galle Fort tours."),
            rating = 4.7f,
            reviewsCount = 980
        ),
        Destination(
            id = "hikkaduwa",
            name = "Hikkaduwa Sanctuary",
            category = "Beaches",
            description = "Famous for coral reefs, giant marine turtles swimming right up to the shore, board surfing, and absolute beachfront dining circles.",
            history = "One of Sri Lanka's earliest tourist hubs, established in the Hippie era of the 1970s. It is also an official marine national park.",
            bestTime = "November to April",
            weather = "Humid & Sunny, 30°C",
            suitabilityScore = 88,
            hours = "8:00 AM - 6:00 PM (Sanctuary Office)",
            ticketPrice = "Free for Beach (Glass bottom boat: $15)",
            lat = 6.1395,
            lng = 80.1011,
            imageResUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("bentota_beach_resort", "hikka_view"),
            restaurants = listOf("hikka_crab", "curry_leaf"),
            tips = listOf("Giant sea turtles frequent the shallow shore near Hikka Tranz daily between 8 AM and 10 AM.", "Do not step on the corals; use reef-safe sunscreen if possible."),
            rating = 4.6f,
            reviewsCount = 750
        ),
        Destination(
            id = "arugambay",
            name = "Arugam Bay Surf",
            category = "Beaches",
            description = "A world-renowned surf capital with incredible point breaks, bohemian atmosphere, and close proximity to Kumana National Park.",
            history = "Originally a small Muslim fishing community. Discovered by global surf pioneers in the 1980s, turning it into a seasonal surf paradise.",
            bestTime = "May to September",
            weather = "Dry & Windy, 32°C",
            suitabilityScore = 96,
            hours = "Open 24/7",
            ticketPrice = "Free Entry",
            lat = 6.8422,
            lng = 81.8311,
            imageResUrl = "https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("cape_weligama", "clock_tower_hostel"),
            restaurants = listOf("cafe_chill", "fisherman_wharf"),
            tips = listOf("Rent a high-quality surfboard at Main Point or Baby Point.", "Great sunset crawls from Elephant Rock nearby."),
            rating = 4.9f,
            reviewsCount = 1150
        ),

        // Mountains
        Destination(
            id = "ellarock",
            name = "Ella Rock Peak",
            category = "Mountains",
            description = "An energetic and rewarding hiking peak offering panoramic views of the Ella Gap, misty ridges, and vast tea valleys below.",
            history = "Legends say King Ravana hid in the caves near Ella Rock while holding Princess Sita captive, surrounded by dense high altitude forests.",
            bestTime = "January to May",
            weather = "Misty, 19°C",
            suitabilityScore = 92,
            hours = "Best in Daylight (5:00 AM - 5:00 PM)",
            ticketPrice = "Free Entry (Guides usually cost $15)",
            lat = 6.8667,
            lng = 81.0464,
            imageResUrl = "https://images.unsplash.com/photo-1545167622-3a6ac756afa4?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("ceylon_tea_trails", "ella_mount_view"),
            restaurants = listOf("cafe_chill", "nuga_gama"),
            tips = listOf("Start the hike latest by 6:00 AM to beat the mid-day heat and low-hanging cloud blockages.", "The trail crosses the railway line; watch out for passing trains!"),
            rating = 4.8f,
            reviewsCount = 1650
        ),
        Destination(
            id = "little_adams_peak",
            name = "Little Adam's Peak",
            category = "Mountains",
            description = "A moderate, highly aesthetic trail weaving past lush tea factories and scenic lookouts, ideal for sunset or sunrise watchers.",
            history = "Named after the sacred Adam's Peak (Sri Pada) due to its similar iconic conical shape, though it's much easier to scale.",
            bestTime = "Year-round",
            weather = "Pleasant, 21°C",
            suitabilityScore = 98,
            hours = "Open 24/7",
            ticketPrice = "Free",
            lat = 6.8631,
            lng = 81.0614,
            imageResUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("ella_mount_view", "clock_tower_hostel"),
            restaurants = listOf("cafe_chill", "upalis_ceylon"),
            tips = listOf("Excellent zip-lining adventure is located near the base trail.", "Watch out for workers picking tea leaves and offer a polite greeting."),
            rating = 4.7f,
            reviewsCount = 2100
        ),
        Destination(
            id = "sigiriya",
            name = "Sigiriya Rock Fortress",
            category = "Historical Sites",
            description = "An ancient, mind-boggling rock columns fortress 200m high, holding an architectural masterpiece palace, symmetrical water gardens, and epic frescoes.",
            history = "Built by rogue King Kashyapa in the 5th century AD as a secure sky capital. It served later as a Buddhist monastery before falling into nature.",
            bestTime = "December to April",
            weather = "Sunny/Humid, 31°C",
            suitabilityScore = 97,
            hours = "6:30 AM - 5:30 PM",
            ticketPrice = "$36 for foreigners, 50 LKR for locals",
            lat = 7.9570,
            lng = 80.7603,
            imageResUrl = "https://images.unsplash.com/photo-1588598130619-3ec22247c493?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("heritance_kandalama", "sigiriya_rockside"),
            restaurants = listOf("nuga_gama", "curry_leaf"),
            tips = listOf("Ensure your knees and shoulders are covered at the monastic layers.", "Climb Sigiriya at 7 AM; carry plenty of water and wear sturdy hiking shoes.", "Avoid making loud noises near the hornet nests on the rock shelf!"),
            rating = 4.9f,
            reviewsCount = 4500
        ),
        Destination(
            id = "pidurangala",
            name = "Pidurangala Rock",
            category = "Mountains",
            description = "An adjacent giant outcrop rock offering the absolute best 360-degree dramatic postcard view of Sigiriya Fortress floating in green forests.",
            history = "King Kashyapa relocated the Buddhist monks residing on Sigiriya to a newly built gilded temple complex on Pidurangala in 477 AD.",
            bestTime = "December to April",
            weather = "Humid, 29°C",
            suitabilityScore = 93,
            hours = "5:00 AM - 6:00 PM",
            ticketPrice = "1000 LKR ($3)",
            lat = 7.9626,
            lng = 80.7628,
            imageResUrl = "https://images.unsplash.com/photo-1586861635167-e5223aadc9fe?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("sigiriya_rockside", "heritance_kandalama"),
            restaurants = listOf("nuga_gama", "flow_restaurant"),
            tips = listOf("You must pass through an active Buddhist temple at the base; cover legs & shoulders (sarongs provided).", "The final 15 minutes of the climb requires scrambling over large boulders. Wear rubber-grip footwear."),
            rating = 4.8f,
            reviewsCount = 1890
        ),

        // Waterfalls
        Destination(
            id = "diyaluma",
            name = "Diyaluma Falls",
            category = "Waterfalls",
            description = "The 2nd highest waterfall in Sri Lanka, offering incredible multi-tier natural plunge pools and infinity baths right at the edge of the cliff peak.",
            history = "Local folklore tells of a tragic love story of a young regional prince and a low-caste maiden escaping their pursuers.",
            bestTime = "January to May",
            weather = "Cool & Misty, 22°C",
            suitabilityScore = 94,
            hours = "Open 24/7",
            ticketPrice = "Free (Local tuk-tuk guides to the top: $10)",
            lat = 6.7322,
            lng = 81.0314,
            imageResUrl = "https://images.unsplash.com/photo-1433832597046-4f10e10ac764?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("ceylon_tea_trails", "ella_mount_view"),
            restaurants = listOf("cafe_chill", "curry_leaf"),
            tips = listOf("Take a tuk-tuk from Wellawaya to the upper fall trail head, then hike down to the natural infinity pools.", "Be extremely careful of wet rocky edges; the drop is over 220 meters!"),
            rating = 4.8f,
            reviewsCount = 890
        ),
        Destination(
            id = "ravana_falls",
            name = "Ravana Waterfall",
            category = "Waterfalls",
            description = "A magnificent roadside waterfall crashing in wild cascades down limestone cliffs, right in the heart of the scenic Ella gap district.",
            history = "Concealed behind the falls is the Ravana Cave, where legend states Princess Sita was kept hidden under guard.",
            bestTime = "September to January (Monsoon rush)",
            weather = "Breezy/Wet, 20°C",
            suitabilityScore = 85,
            hours = "Open 24/7",
            ticketPrice = "Free",
            lat = 6.8414,
            lng = 81.0539,
            imageResUrl = "https://images.unsplash.com/photo-1473448912268-2022ce9509d8?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("ella_mount_view", "clock_tower_hostel"),
            restaurants = listOf("cafe_chill", "upalis_ceylon"),
            tips = listOf("A popular quick stopover on the way to Ella town; great for photographic roadside snacks.", "Do not swim at the base pool; strong undertows are extremely dangerous."),
            rating = 4.5f,
            reviewsCount = 1350
        ),

        // Wildlife
        Destination(
            id = "yala",
            name = "Yala Safari Lands",
            category = "Wildlife",
            description = "National park with the highest leopard concentration density in the world, alongside massive herds of Asian elephants, sloth bears, crocodiles.",
            history = "Established as an official Sanctuary in 1900 during the British colonial era, later designated a national park in 1938.",
            bestTime = "February to June (Dry season)",
            weather = "Arid & Hot, 33°C",
            suitabilityScore = 96,
            hours = "6:00 AM - 6:00 PM (Closed Sept-Oct for drought rehabilitation)",
            ticketPrice = "$25 per person plus Jeep rental ($45)",
            lat = 6.3695,
            lng = 81.5173,
            imageResUrl = "https://images.unsplash.com/photo-1547471080-7cc2caa01a7e?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("yala_wild_resort", "anantara_haven"),
            restaurants = listOf("curry_leaf", "fisherman_wharf"),
            tips = listOf("Book a morning safari starting at 5:30 AM for peak leopard activity.", "Bring binoculars and dust protection scarfs for open air Jeep travel."),
            rating = 4.9f,
            reviewsCount = 3100
        ),
        Destination(
            id = "udawalawe",
            name = "Udawalawe Sanctuary",
            category = "Wildlife",
            description = "An scenic reservoir basin surrounded by savannah shrub, guaranteeing sightings of hundreds of wild elephants, majestic eagles, water buffalo.",
            history = "Declared a national park in 1972 to provide a sanctuary for wild animals displaced by the construction of the massive Udawalawe reservoir.",
            bestTime = "Year-round",
            weather = "Sunny, 31°C",
            suitabilityScore = 95,
            hours = "6:00 AM - 6:00 PM",
            ticketPrice = "$20 per person plus Jeep",
            lat = 6.4385,
            lng = 80.8814,
            imageResUrl = "https://images.unsplash.com/photo-1549488344-1f9b8d2bd1f3?auto=format&fit=crop&w=800&q=80",
            hotels = listOf("anantara_haven", "sigiriya_rockside"),
            restaurants = listOf("upalis_ceylon", "nuga_gama"),
            tips = listOf("Excellent option for families. Elephant Transit Home nearby feeds orphans milk every 3 hours.", "No walking inside the park is allowed. Stay enclosed in registered jeeps."),
            rating = 4.7f,
            reviewsCount = 1480
        )
    )

    val hotels = listOf(
        Hotel(
            id = "cape_weligama",
            name = "Cape Weligama Resort",
            category = "Luxury Hotels",
            rating = 4.9f,
            reviewsCount = 420,
            pricePerNight = "$340",
            imageUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=800&q=80",
            amenities = listOf("Crescent Infinity Pool", "Private Butler Service", "Cliff-top Dining", "Luxury Spa", "Free Wi-Fi"),
            bookingLink = "https://www.resplendentceylon.com/capeweligama/",
            description = "An extravagant cliff-top retreat that sets a phenomenal standard for hospitality in Sri Lanka, featuring expansive villas looking out to sea."
        ),
        Hotel(
            id = "heritance_kandalama",
            name = "Heritance Kandalama",
            category = "Luxury Hotels",
            rating = 4.8f,
            reviewsCount = 950,
            pricePerNight = "$180",
            imageUrl = "https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=800&q=80",
            amenities = listOf("Eco-designed pool", "Jungle architecture", "Monkey watching", "Fine dining", "Award-winning organic spa"),
            bookingLink = "https://www.heritancehotels.com/kandalama/",
            description = "An architectural marvel by Geoffry Bawa, built into a massive forest rock face, seamlessly blending nature, wildlife, and premium luxury."
        ),
        Hotel(
            id = "yala_wild_resort",
            name = "Cinnamon Wild Yala",
            category = "Resorts",
            rating = 4.7f,
            reviewsCount = 680,
            pricePerNight = "$140",
            imageUrl = "https://images.unsplash.com/photo-1564507592333-c60657eea523?auto=format&fit=crop&w=800&q=80",
            amenities = listOf("Rustic Jungle Cabins", "Free Wi-Fi", "Elephant warning system", "Outdoor Pool", "Observation deck"),
            bookingLink = "https://www.cinnamonhotels.com/cinnamonwildyala",
            description = "Located right on the border of Yala National Park, where elephants frequently walk past your private rustic cabin."
        ),
        Hotel(
            id = "ella_mount_view",
            name = "Ella Mount View Guest",
            category = "Budget Hotels",
            rating = 4.6f,
            reviewsCount = 290,
            pricePerNight = "$35",
            imageUrl = "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?auto=format&fit=crop&w=800&q=80",
            amenities = listOf("Panoramic balcony", "Hot water", "Fresh local tea", "Free Wi-Fi", "Scooter rentals"),
            bookingLink = "https://www.booking.com",
            description = "Extremely clean guest house with an award-winning view of Ella Gap, run by a warm and hospitable family."
        ),
        (Hotel(
            id = "clock_tower_hostel",
            name = "The Clock Tower Hostel",
            category = "Budget Hotels",
            rating = 4.5f,
            reviewsCount = 140,
            pricePerNight = "$12",
            imageUrl = "https://images.unsplash.com/photo-1555854877-bab0e564b8d5?auto=format&fit=crop&w=800&q=80",
            amenities = listOf("Bunk beds", "Shared lounge", "Rooftop kitchen", "Free Wi-Fi", "Billiards board"),
            bookingLink = "https://www.hostelworld.com",
            description = "The absolute best social base for backpackers and solo travelers, offering modern shared facilities and cold local Lion stout."
        ))
    )

    val restaurants = listOf(
        Restaurant(
            id = "curry_leaf",
            name = "Curry Leaf Gastronomy",
            category = "Sri Lankan Food",
            rating = 4.7f,
            reviewsCount = 1120,
            priceRange = "$$",
            imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=800&q=80",
            menuItems = listOf("Spicy Lagoon Mud Crab", "Pol Roti", "Kottu Roti", "Egg Hoppers", "Creamy dhal curry"),
            locationDescription = "Inside Cinnamon Grand, Colombo"
        ),
        Restaurant(
            id = "cafe_chill",
            name = "Cafe Chill Ella",
            category = "Cafes",
            rating = 4.8f,
            reviewsCount = 3800,
            priceRange = "$$",
            imageUrl = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=800&q=80",
            menuItems = listOf("Lamprais", "Chill Special Burger", "Ella Gap Salad", "Passion fruit Mojito", "Sri Lankan milk tea"),
            locationDescription = "Main Street, Ella"
        ),
        Restaurant(
            id = "fisherman_wharf",
            name = "Fisherman Wharf",
            category = "Seafood",
            rating = 4.6f,
            reviewsCount = 540,
            priceRange = "$$$",
            imageUrl = "https://images.unsplash.com/photo-1473093295043-cdd812d0e601?auto=format&fit=crop&w=800&q=80",
            menuItems = listOf("Jumbo Garlic Tiger Prawns", "Grilled Snapper", "Devilled Cuttlefish", "Cold Beer"),
            locationDescription = "Beach Road, Mirissa"
        ),
        Restaurant(
            id = "nuga_gama",
            name = "Nuga Gama Rural Kitchen",
            category = "Sri Lankan Food",
            rating = 4.9f,
            reviewsCount = 1650,
            priceRange = "$$$",
            imageUrl = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=800&q=80",
            menuItems = listOf("Mutton Black Curry", "Manioc with Pol Sambol", "Buffalo Curd with Kithul Treacle", "Sri Lankan Buffet"),
            locationDescription = "Under the 200-year-old banyan tree, Cinnamon Lakeside, Colombo"
        )
    )
}
