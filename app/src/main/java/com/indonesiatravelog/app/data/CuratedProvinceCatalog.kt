package com.indonesiatravelog.app.data

import androidx.annotation.DrawableRes
import com.indonesiatravelog.app.R

object CuratedProvinceCatalog {

    val coatOfArmsUrls: Map<String, String> = mapOf(
        "dki-jakarta" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/eb/Coat_of_arms_of_Jakarta.svg/250px-Coat_of_arms_of_Jakarta.svg.png",
        "banten" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/52/Coat_of_arms_of_Banten.svg/250px-Coat_of_arms_of_Banten.svg.png",
        "west-java" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/99/Coat_of_arms_of_West_Java.svg/250px-Coat_of_arms_of_West_Java.svg.png",
        "central-java" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bd/Coat_of_arms_of_Central_Java.svg/250px-Coat_of_arms_of_Central_Java.svg.png",
        "special-region-of-yogyakarta" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b8/Coat_of_arms_of_Yogyakarta.svg/250px-Coat_of_arms_of_Yogyakarta.svg.png",
        "east-java" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/74/Coat_of_arms_of_East_Java.svg/250px-Coat_of_arms_of_East_Java.svg.png",
        "aceh" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/41/Coat_of_arms_of_Aceh.svg/250px-Coat_of_arms_of_Aceh.svg.png",
        "north-sumatra" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c8/Coat_of_arms_of_North_Sumatra.svg/250px-Coat_of_arms_of_North_Sumatra.svg.png",
        "west-sumatra" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/56/Coat_of_arms_West_Sumatera.png/250px-Coat_of_arms_West_Sumatera.png",
        "riau" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0b/Coat_of_arms_of_Riau.svg/250px-Coat_of_arms_of_Riau.svg.png",
        "jambi" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ca/Logo_Resmi_Provinsi_Jambi.png/250px-Logo_Resmi_Provinsi_Jambi.png",
        "bengkulu" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/54/Coat_of_arms_of_Bengkulu.svg/250px-Coat_of_arms_of_Bengkulu.svg.png",
        "south-sumatra" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/45/Coat_of_arms_of_South_Sumatra.svg/250px-Coat_of_arms_of_South_Sumatra.svg.png",
        "lampung" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f0/Coat_of_arms_of_Lampung.svg/250px-Coat_of_arms_of_Lampung.svg.png",
        "bangka-belitung" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/08/Coat_of_arms_of_Bangka_Belitung_Islands.svg/250px-Coat_of_arms_of_Bangka_Belitung_Islands.svg.png",
        "riau-islands" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/54/Coat_of_arms_of_Riau_Islands.svg/250px-Coat_of_arms_of_Riau_Islands.svg.png",
        "west-kalimantan" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5d/Coat_of_arms_of_West_Kalimantan.svg/250px-Coat_of_arms_of_West_Kalimantan.svg.png",
        "east-kalimantan" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bc/Coat_of_arms_of_East_Kalimantan.svg/250px-Coat_of_arms_of_East_Kalimantan.svg.png",
        "south-kalimantan" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a6/Coat_of_arms_of_South_Kalimantan.svg/250px-Coat_of_arms_of_South_Kalimantan.svg.png",
        "central-kalimantan" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4e/Coat_of_arms_of_Central_Kalimantan.svg/250px-Coat_of_arms_of_Central_Kalimantan.svg.png",
        "north-kalimantan" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/21/Coat_of_arms_of_North_Kalimantan_%282021_version%29.svg/250px-Coat_of_arms_of_North_Kalimantan_%282021_version%29.svg.png",
        "gorontalo" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/01/Coat_of_arms_of_Gorontalo.svg/250px-Coat_of_arms_of_Gorontalo.svg.png",
        "west-sulawesi" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/89/Coat_of_arms_of_West_Sulawesi.svg/250px-Coat_of_arms_of_West_Sulawesi.svg.png",
        "central-sulawesi" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/46/Coat_of_arms_of_Central_Sulawesi.svg/250px-Coat_of_arms_of_Central_Sulawesi.svg.png",
        "north-sulawesi" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/68/Coat_of_arms_of_North_Sulawesi.svg/250px-Coat_of_arms_of_North_Sulawesi.svg.png",
        "southeast-sulawesi" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/31/Coat_of_arms_of_Southeast_Sulawesi.svg/250px-Coat_of_arms_of_Southeast_Sulawesi.svg.png",
        "south-sulawesi" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/67/Coat_of_arms_of_South_Sulawesi.svg/250px-Coat_of_arms_of_South_Sulawesi.svg.png",
        "papua" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/98/Coat_of_arms_of_Papua_2.svg/250px-Coat_of_arms_of_Papua_2.svg.png",
        "west-papua" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/de/Coat_of_arms_of_West_Papua.svg/250px-Coat_of_arms_of_West_Papua.svg.png",
        "central-papua" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/96/Lambang_Papua_Tengah.png/250px-Lambang_Papua_Tengah.png",
        "highland-papua" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/27/Lambang_Papua_Pegunungan.svg/250px-Lambang_Papua_Pegunungan.svg.png",
        "south-papua" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/aa/Logo_Papua_Selatan.png/250px-Logo_Papua_Selatan.png",
        "southwest-papua" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/97/Logo_Papua_Barat_Daya1.png/250px-Logo_Papua_Barat_Daya1.png",
        "bali" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ee/Official_seal_of_the_Province_of_Bali.png/250px-Official_seal_of_the_Province_of_Bali.png",
        "east-nusa-tenggara" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e9/Coat_of_Arms_of_East_Nusa_Tenggara_NEW.png/250px-Coat_of_Arms_of_East_Nusa_Tenggara_NEW.png",
        "west-nusa-tenggara" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/51/Coat_of_arms_of_West_Nusa_Tenggara.svg/250px-Coat_of_arms_of_West_Nusa_Tenggara.svg.png",
        "maluku" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/39/Coat_of_arms_of_Maluku.svg/250px-Coat_of_arms_of_Maluku.svg.png",
        "north-maluku" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/73/Coat_of_arms_of_North_Maluku.svg/250px-Coat_of_arms_of_North_Maluku.svg.png"
    )

    private val emblemDrawables: Map<String, Int> = mapOf(
        "dki-jakarta" to R.drawable.emblem_dki_jakarta,
        "banten" to R.drawable.emblem_banten,
        "west-java" to R.drawable.emblem_west_java,
        "central-java" to R.drawable.emblem_central_java,
        "special-region-of-yogyakarta" to R.drawable.emblem_special_region_of_yogyakarta,
        "east-java" to R.drawable.emblem_east_java,
        "aceh" to R.drawable.emblem_aceh,
        "north-sumatra" to R.drawable.emblem_north_sumatra,
        "west-sumatra" to R.drawable.emblem_west_sumatra,
        "riau" to R.drawable.emblem_riau,
        "jambi" to R.drawable.emblem_jambi,
        "bengkulu" to R.drawable.emblem_bengkulu,
        "south-sumatra" to R.drawable.emblem_south_sumatra,
        "lampung" to R.drawable.emblem_lampung,
        "bangka-belitung" to R.drawable.emblem_bangka_belitung,
        "riau-islands" to R.drawable.emblem_riau_islands,
        "west-kalimantan" to R.drawable.emblem_west_kalimantan,
        "east-kalimantan" to R.drawable.emblem_east_kalimantan,
        "south-kalimantan" to R.drawable.emblem_south_kalimantan,
        "central-kalimantan" to R.drawable.emblem_central_kalimantan,
        "north-kalimantan" to R.drawable.emblem_north_kalimantan,
        "gorontalo" to R.drawable.emblem_gorontalo,
        "west-sulawesi" to R.drawable.emblem_west_sulawesi,
        "central-sulawesi" to R.drawable.emblem_central_sulawesi,
        "north-sulawesi" to R.drawable.emblem_north_sulawesi,
        "southeast-sulawesi" to R.drawable.emblem_southeast_sulawesi,
        "south-sulawesi" to R.drawable.emblem_south_sulawesi,
        "papua" to R.drawable.emblem_papua,
        "west-papua" to R.drawable.emblem_west_papua,
        "central-papua" to R.drawable.emblem_central_papua,
        "highland-papua" to R.drawable.emblem_highland_papua,
        "south-papua" to R.drawable.emblem_south_papua,
        "southwest-papua" to R.drawable.emblem_southwest_papua,
        "bali" to R.drawable.emblem_bali,
        "east-nusa-tenggara" to R.drawable.emblem_east_nusa_tenggara,
        "west-nusa-tenggara" to R.drawable.emblem_west_nusa_tenggara,
        "maluku" to R.drawable.emblem_maluku,
        "north-maluku" to R.drawable.emblem_north_maluku
    )

    val aboutBySlug: Map<String, String> = mapOf(
        "dki-jakarta" to (
            "DKI Jakarta is the capital city of Indonesia and is the center of government, business and the country's economy. Jakarta is the largest city in Indonesia, located on the west coast of Java Island, with status as a special region that is not included in other provinces.\n\n" +
                "Jakarta is a multicultural city with great influence from various ethnic groups and cultures in Indonesia. Many immigrants come from other regions, making Jakarta a cultural melting pot.\n\n" +
                "The Betawi tribe is the original tribe of Jakarta, but Jakarta is also inhabited by various tribes from all over Indonesia, such as Javanese, Sundanese, Minangkabau, and others."
            ),
        "banten" to (
            "Banten occupies the westernmost peninsula of Java Island, bordered by the Sunda Strait to the west and DKI Jakarta to the east. Anchored by its capital Serang and coastal gateways such as Anyer and Carita, the province links Java's western shores with Sumatra.\n\n" +
                "Historically the heartland of the 16th-century Banten Sultanate, the region blends royal maritime ruins, colonial fortresses, and lush conservation forests inside UNESCO-listed Ujung Kulon National Park.\n\n" +
                "Banten is home to indigenous Sundanese-Bantenese communities as well as the Baduy people who preserve ancestral customs in the Kendeng highlands alongside Javanese coastal settlers."
            ),
        "west-java" to (
            "West Java spans fertile volcanic highlands and scenic coastlines across the western third of Java, with Bandung as its elevated cultural capital surrounded by tea plantations and mist-covered calderas.\n\n" +
                "Often called Tanah Pasundan, the province balances heritage sites, botanical gardens, and modern creative districts with iconic craters including Tangkuban Perahu and Kawah Putih.\n\n" +
                "The Sundanese people form the majority population of West Java, renowned for angklung bamboo music, degung ensembles, Cirebonese coastal batik, and fresh highland culinary traditions."
            ),
        "central-java" to (
            "Central Java lies at the geographical and historical core of Java Island, stretching from the rugged Dieng Plateau and Mount Merapi slopes to calm Java Sea harbors around its capital Semarang.\n\n" +
                "Celebrated as a cradle of ancient civilizations, Central Java preserves monumental stone temples including Borobudur and Prambanan border sanctuaries alongside Solo and Semarang's heritage quarters.\n\n" +
                "The Javanese people shape the province's refined etiquette, shadow puppetry (wayang kulit), gamelan orchestras, and intricate Solo and Pekalongan batik craftspeople."
            ),
        "special-region-of-yogyakarta" to (
            "The Special Region of Yogyakarta sits on the southern coast of central Java facing the Indian Ocean, governed by its living Sultanate charter and vibrant university neighborhoods.\n\n" +
                "Renowned nationwide as Kota Pelajar and Kota Budaya, Yogyakarta unites royal palace complexes, limestone Karst caves in Gunungkidul, and the scenic Malioboro promenade beneath Mount Merapi.\n\n" +
                "Javanese court artisans and scholars preserve classical dance, wayang performance, silver smithing in Kotagede, and sweet spiced specialties led by Gudeg."
            ),
        "east-java" to (
            "East Java spans the eastern section of Java plus Madura Island, anchored by Indonesia's second-largest metropolis Surabaya and dramatic volcanic chains across Tengger and Ijen highlands.\n\n" +
                "From Majapahit archaeological remains in Trowulan to sunrise panoramas over Mount Bromo and rare nocturnal blue fire in Kawah Ijen, the province offers striking geological diversity.\n\n" +
                "Javanese communities live alongside the Madurese people of Madura Strait, the Tenggerese highland guardians of Bromo, and the Osing people of Banyuwangi."
            ),
        "aceh" to (
            "Aceh sits at the northwestern tip of Sumatra Island overlooking the Andaman Sea and Indian Ocean, with Banda Aceh serving as Indonesia's westernmost gateway.\n\n" +
                "Historically known as Serambi Mekah, the province blends Baiturrahman Grand Mosque heritage, Sabang's Kilometer Zero cliffs, and clear coral reefs around Weh Island.\n\n" +
                "Acehnese coastal residents share the province with Gayo coffee highlands communities, Alas valley clans, Kluet, Tamiang, and Simeulue islanders."
            ),
        "north-sumatra" to (
            "North Sumatra stretches from the Malacca Strait to the Indian Ocean with Medan as its lively metropolis and highland valleys cradling Lake Toba—the largest volcanic lake on Earth.\n\n" +
                "The province combines historic sultanate landmarks, orangutan rainforest conservation in Bukit Lawang, and volcanic islands including Samosir rising from Lake Toba.\n\n" +
                "Batak groups (Toba, Karo, Simalungun, Pakpak, Mandailing, Angkola), Deli Malays, Nias islanders, Javanese, and Peranakan communities shape its vibrant mosaic."
            ),
        "west-sumatra" to (
            "West Sumatra traces the scenic Bukit Barisan mountain spine along Sumatra's western coast, anchored by Padang and the highland market city of Bukittinggi.\n\n" +
                "Famous for sweeping rice terraces, volcanic crater lakes like Maninjau and Singkarak, steep Harau Valley canyons, and Mentawai surfing reefs, the landscape rewards slow overland exploration.\n\n" +
                "The matrilineal Minangkabau people and Mentawai archipelago clans preserve Rumah Gadang horn-roofed halls, Silat traditions, and globally beloved Rendang cuisine."
            ),
        "riau" to (
            "Riau spans eastern Sumatra's broad river basins and peatland forests facing the Strait of Malacca, with Pekanbaru as its commercial heart along the Siak River.\n\n" +
                "Its history reflects classical Malay maritime sultanates, preserved in the Siak Sri Indrapura Palace and ancient Muara Takus brick stupas set inside misty riverside groves.\n\n" +
                "Riau Malays live alongside Sakai, Talang Mamak, Akit, and Bonai indigenous groups, plus Minangkabau, Batak, and Bugis trading communities."
            ),
        "jambi" to (
            "Jambi stretches across central-eastern Sumatra from the towering volcanic peak of Mount Kerinci down to wide Batanghari river plains around Jambi City.\n\n" +
                "The province safeguards Indonesia's largest brick temple complex at Muaro Jambi alongside pristine kerinci rainforests, mist-drenched Lake Kaco, and emerald highland tea estates.\n\n" +
                "Jambi Malays, Kerinci valley communities, and nomadic Kubu (Orang Rimba) forest guardians maintain deep oral folklore, songket weaving, and riverine culinary customs."
            ),
        "bengkulu" to (
            "Bengkulu hugs the southwestern Indian Ocean coastline of Sumatra, framed by steep Bukit Barisan cloud forests and long black-sand and golden surf beaches.\n\n" +
                "Once a British East India Company trading outpost anchored by 18th-century Fort Marlborough, Bengkulu is also famed botanically as habitat of the giant Rafflesia arnoldii bloom.\n\n" +
                "The Rejang, Serawai, Lembak, and Enggano islander communities enrich the province with Dol drum festivals, bespoke besurek calligraphy batik, and coastal seafood."
            ),
        "south-sumatra" to (
            "South Sumatra spreads across lowland marshes and fertile foothills drained by the mighty Musi River, centered on Palembang—one of Southeast Asia's oldest maritime capitals.\n\n" +
                "Echoes of the ancient Sriwijaya kingdom meet landmark Ampera Bridge piers, tranquil pagoda shrines on Kemaro Island, and Pagaralam highland megaliths.\n\n" +
                "Palembang Malays, Komering, Ogan, Basemah, and Musi peoples celebrate songket gold-thread textiles, wooden perahu crafts, and tangy cuko fishcake dishes like Pempek."
            ),
        "lampung" to (
            "Lampung forms the southern gateway of Sumatra Island directly facing the Sunda Strait, centered on Bandar Lampung and scenic bays lined with tropical offshore islets.\n\n" +
                "Renowned for marine parks around Pahawang Island, dolphin-rich Kiluan Bay, Way Kambas elephant sanctuary, and views toward Krakatau volcanoes, Lampung bridges urban convenience with wilderness.\n\n" +
                "The indigenous Lampung Saibatin and Pepadun clans are celebrated for ceremonial Tapis embroidered textiles, wooden tower architecture, and roasted maritime flavors."
            ),
        "bangka-belitung" to (
            "The Bangka Belitung Islands form an archipelago province off Sumatra's southeastern coast, famous for tranquil pale-sand coves punctuated by monumental coastal granite boulders.\n\n" +
                "Separated from Sumatra by the Bangka Strait, islands like Belitung, Lengkuas, and Leebong offer glassy waters, coral snorkeling spots, and historic colonial lighthouses.\n\n" +
                "Bangka and Belitung Malays share island towns with long-established Hakka Chinese communities, resulting in distinctive kopitiam coffee heritage and flavorful seafood stews."
            ),
        "riau-islands" to (
            "The Riau Islands span over 1,700 islands scattered from the South China Sea down to the Singapore Strait, anchored by Batam, Bintan, and historic Tanjungpinang capital.\n\n" +
                "Visitors move easily between tranquil resort lagoons in Lagoi Bay, Anambas granite coves, and classical Malay manuscript shrines on Penyengat Island.\n\n" +
                "Riau Malays and Orang Laut seafaring communities uphold classical Gurindam poetry, traditional boat-building, and spiced gonggong sea snail delicacies."
            ),
        "west-kalimantan" to (
            "West Kalimantan covers western Indonesian Borneo, uniquely crossed by the Equator at its capital Pontianak where the vast Kapuas River winds more than 1,100 kilometers to the sea.\n\n" +
                "Its landscape transitions from waterfront floating piers and Khatulistiwa monuments to emerald Sentarum wetlands and dramatic mountain monoliths around Kelam Hill.\n\n" +
                "Dayak longhouse clans (including Iban, Kanayatn, and Kantu'), Pontianak Malays, and Chinese-Indonesian communities co-create river festivals, ikat weaving, and herbal dishes."
            ),
        "east-kalimantan" to (
            "East Kalimantan overlooks the Makassar Strait across eastern Borneo, anchored by coastal oil port Balikpapan, riverfront Samarinda, and the planned future capital site Nusantara.\n\n" +
                "Offshore in Berau lies the Derawan archipelago—where stingless jellyfish lakes in Kakaban meet green sea turtle reefs in Sangalaki and serene karst caves inland.\n\n" +
                "Kutai Malays, Dayak Kenyah and Bahau tribes, Benuaq artisans, and coastal Bugis mariners maintain beaded crafts, hornbill dances, and freshwater river cuisine."
            ),
        "south-kalimantan" to (
            "South Kalimantan occupies southeastern Borneo around the Barito River delta and capital Banjarbaru near historic canal city Banjarmasin, known across Indonesia as the City of a Thousand Rivers.\n\n" +
                "Travelers wake before dawn for wooden klotok boat markets at Lok Baintan, trek Meratus bamboo rafting gorges, and visit traditional diamond-polishing workshops in Martapura.\n\n" +
                "The Banjar people share highland foothills with Dayak Meratus communities, renowned for sasirangan tie-dyed fabrics and comforting spiced Soto Banjar broth."
            ),
        "central-kalimantan" to (
            "Central Kalimantan stretches across southern Borneo's blackwater peatlands and winding rivers centered on Palangka Raya, surrounded by dense tropical dipterocarp canopy.\n\n" +
                "Its global conservation jewel is Tanjung Puting National Park, where wooden houseboats glide past proboscis monkeys toward wild Bornean orangutan feeding sanctuaries.\n\n" +
                "The Dayak Ngaju, Ot Danum, Ma'anyan, and Bakumpai peoples uphold Sandung heritage architecture, rattan basketry, and harmonious Kaharingan river philosophy."
            ),
        "north-kalimantan" to (
            "North Kalimantan forms the northernmost province of Indonesian Borneo along the border with Sabah and Sarawak, linked by river highways radiating out from Tanjung Selor and Tarakan Island.\n\n" +
                "Much of its interior remains cloaked in misty wilderness inside Kayan Mentarang National Park, revealing untouched mountain waterfalls, orchid valleys, and emerald river rapids.\n\n" +
                "Tidung coastal Malays and highland Dayak Lundayeh, Kenyah, and Kayan communities sustain intricate wooden carving, beaded heirlooms, and salt-pan agriculture."
            ),
        "gorontalo" to (
            "Gorontalo stretches across northern Sulawesi's narrow peninsula between the Celebes Sea and Tomini Gulf, offering calm bays free from heavy crowds around Gorontalo City.\n\n" +
                "Divers admire rare Salvador Dali sponge corals at Olele Marine Park, watch gentle whale sharks near Botubarani village, and climb 16th-century Otanaha fortress walls.\n\n" +
                "The Gorontalese (Hulontalo) and Bajo sea-nomad communities preserve Karawo hand-embroidered textiles, traditional lute music, and spiced corn soup Binte Biluhuta."
            ),
        "west-sulawesi" to (
            "West Sulawesi borders the Makassar Strait along western Sulawesi, centered in coastal Mamuju with steep misty mountain ridges rising straight behind coconut-fringed bays.\n\n" +
                "Its scenic terrain unites coral islets like Karampuang with remote highland coffee terraces and dramatic canyon waterfalls across Polewali Mandar and Mamasa.\n\n" +
                "The Mandar mariners—celebrated across the archipelago for swift Sandeq outrigger sailboats—live alongside Mamasa Toraja highland weavers and Bugis traders."
            ),
        "central-sulawesi" to (
            "Central Sulawesi covers the K-shaped heart of Sulawesi Island, anchored by Palu Bay in the west and stretching east toward tranquil Luwuk coastlines and Tomini Gulf.\n\n" +
                "The province preserves ancient stone megaliths inside Lore Lindu National Park alongside the isolated volcanic and coral atolls of the Togean Islands.\n\n" +
                "Kaili, Pamona, Mori, Banggai, and Saluan peoples uphold bark-cloth craftsmanship, bamboo music ensembles, and flavorful smoked reef specialties."
            ),
        "north-sulawesi" to (
            "North Sulawesi crowns the northern arm of Sulawesi facing the Pacific frontier, centered in seaside Manado with dramatic green volcanoes ringing the Tomohon highlands.\n\n" +
                "World-famous for vertical coral drop-offs in Bunaken Marine Park and rare dwarf tarsiers inside Tangkoko forest, it connects underwater adventure with cool crater lakes.\n\n" +
                "The Minahasa, Sangihe, Talaud, and Bolaang Mongondow communities are famed across Indonesia for brass and kolintang orchestras, celebratory harvests, and bold aromatic cooking."
            ),
        "southeast-sulawesi" to (
            "Southeast Sulawesi extends across Sulawesi's southeastern peninsula and surrounding islands centered on Kendari, flanked by emerald straits and historic stone citadels in Baubau.\n\n" +
                "The province is home to Wakatobi National Park inside the Coral Triangle alongside Buton Island's fortified palace walls—one of the largest stone fortresses on Earth.\n\n" +
                "Tolaki, Butonese, Muna, Moronene, and Bajo stilt-village communities uphold intricate tenun weaving, traditional maritime navigation, and coastal grilled fish culture."
            ),
        "south-sulawesi" to (
            "South Sulawesi commands the southwestern peninsula of Sulawesi Island from historic trading port Makassar northward through towering limestone karsts into misty central highlands.\n\n" +
                "The province stretches from Fort Rotterdam and Rammang-Rammang karst caves up to the dramatic boat-roofed ancestral villages of Tana Toraja.\n\n" +
                "Bugis and Makassarese shipbuilders—creators of the iconic Pinisi schooner—live alongside Torajan woodcarvers and Konjo weavers in rich culinary hubs famed for Coto Makassar."
            ),
        "papua" to (
            "Papua Province encompasses Indonesia's northeastern Pacific coast around its capital Jayapura, Biak coral reefs, and Cenderawasih archipelago bays overlooking vast mountain ranges.\n\n" +
                "Framed by the Cyclops Mountains dropping directly into island-dotted Lake Sentani, the province blends Pacific shoreline vistas with highland lake festivals.\n\n" +
                "Sentani, Biak, Tabi, and Saireri indigenous clans sustain intricate bark paintings, noken knotted bags, carved war canoes, and sago culinary heritage."
            ),
        "west-papua" to (
            "West Papua spans the rugged Bird's Head Peninsula and Bomberai bays around its capital Manokwari, carpeted by untouched lowland rainforests meeting calm blue gulfs.\n\n" +
                "Famed for whale sharks swimming off Kwatisore, misty Arfak cloud forests bursting with birds of paradise, and clear coastal caves, it ranks high for eco-adventure.\n\n" +
                "Arfak, Hatam, Sebyar, and Fakfak communities uphold highlander stone craftsmanship, nutmeg groves, and ancestral reef stewardship traditions."
            ),
        "central-papua" to (
            "Central Papua links the sunlit beaches of Nabire along Cenderawasih Bay upward through dense jungle canyons toward Indonesia's highest glacier-capped summit, Puncak Jaya.\n\n" +
                "The province brings together calm year-round whale shark marine sanctuaries, dramatic river gorges in Mimika, and misty high-altitude lakes in Paniai.\n\n" +
                "Mee, Moni, Amungme, and Kamoro communities preserve extraordinary wood-carving totems, woven noken baskets, and sweet potato roasting pits."
            ),
        "highland-papua" to (
            "Highland Papua is Indonesia's only landlocked province, nestled across fertile highland valleys centered on Wamena inside the towering Jayawijaya mountain spine.\n\n" +
                "Dramatic limestone cliffs enclose the emerald Baliem Valley where morning mist drifts over terraced sweet potato gardens and crystal mountain streams.\n\n" +
                "The Dani, Lani, Yali, Nduga, and Hubula highland peoples gather annually at the Baliem Valley Cultural Festival to share music, dance, and barapen stone-cooked feasts."
            ),
        "south-papua" to (
            "South Papua spreads across Indonesia's southeasternmost frontier around coastal town Merauke, shaped by wide monsoon rivers, winding mangroves, and expansive savannas.\n\n" +
                "Renowned for Wasur National Park's birding wetlands, towering orange musamus termite spires, and Indonesia's easternmost dawn at Sota border post.\n\n" +
                "The Marind, Asmat, Muyu, and Mandobo peoples are celebrated worldwide—especially Asmat woodcarvers—for expressive shields, carved bisj poles, and sago stewardship."
            ),
        "southwest-papua" to (
            "Southwest Papua forms the western gateway of Papua anchored by coastal port city Sorong and stretching directly out across the limestone archipelago of Raja Ampat.\n\n" +
                "Home to iconic Piaynemo and Wayag karst viewpoints, turquoise lagoons, and hidden jellyfish coves, its waters protect the richest coral biodiversity recorded anywhere.\n\n" +
                "Moi, Maybrat, Tehit, and Raja Ampat Ma'ya clans sustain traditional sasi marine conservation laws alongside vibrant drum dances and grilled fresh seafood."
            ),
        "bali" to (
            "Bali sits just east of Java across the Bali Strait, anchored by cultural capital Denpasar, terraced emerald hills around Ubud, and dramatic volcanic peaks led by Mount Agung.\n\n" +
                "Known globally as the Island of the Gods, Bali unites centuries-old cliff temples like Uluwatu and Tanah Lot, sacred water palaces, and renowned surfing coastlines.\n\n" +
                "The Balinese and Bali Aga highland communities weave Subak irrigation harmony, daily floral offerings, intricate gamelan dance dramas, and spiced feasts such as Ayam Betutu."
            ),
        "east-nusa-tenggara" to (
            "East Nusa Tenggara spans more than 500 sun-drenched volcanic and coral islands across eastern Lesser Sunda, including Flores, Sumba, Timor, Alor, and Komodo waters.\n\n" +
                "Framed by Padar Island's tri-bay ridges, the tri-colored crater lakes of Kelimutu, Sumba waterfalls, and Labuan Bajo sailing routes, its terrain feels cinematic.\n\n" +
                "Manggarai, Sumbanese, Atoni, Lamaholot, and Sabu communities guard wild Komodo dragons alongside hand-spun ikat weavings, caci whip dances, and megalithic stone villages."
            ),
        "west-nusa-tenggara" to (
            "West Nusa Tenggara centers on the twin islands of Lombok and Sumbawa east of Bali, governed from Mataram beneath the brooding volcanic silhouette of Mount Rinjani.\n\n" +
                "Travelers move effortlessly from powdery coral sands on Gili Trawangan and Gili Air to crater lake hikes at Segara Anak and world-class surf waves in Mandalika and Lakey Peak.\n\n" +
                "The Sasak people of Lombok along with Samawa and Mbojo communities of Sumbawa celebrate woven Songket cloth, Peresean traditions, and fiery Ayam Taliwang."
            ),
        "maluku" to (
            "Maluku encompasses the storied central and southern Spice Islands scattered across deep Banda and Seram seas, anchored by harbor capital Ambon.\n\n" +
                "Famed globally for Banda Neira's nutmeg groves and colonial sea forts beneath Mount Api, calm turquoise lagoons on Ora Beach, and ultra-fine sands in Kei Islands.\n\n" +
                "Ambonese, Bandanese, Kei, and Tanimbar peoples unite Indonesia's celebrated City of Music heritage with pela-gandong kinship bonds and sago-spice cuisine."
            ),
        "north-maluku" to (
            "North Maluku forms the northern Spice Islands archipelago crowned by twin conical volcanic islands of Ternate and Tidore rising dramatically out of the Halmahera Sea.\n\n" +
                "Historic clove sultanates, misty crater lakes like Tolire, black volcanic sands, and untouched coral lagoons across Morotai and Halmahera define its rugged charm.\n\n" +
                "Ternate, Tidore, Tobelo, and Halmahera communities uphold centuries-old sultanate traditions, maritime craftsmanship, and fragrant nutmeg-infused dishes."
            )
    )

    @DrawableRes
    fun emblemDrawableRes(slug: String): Int? = emblemDrawables[slug]

    fun resolveProvinceAbout(province: ProvinceDto): String {
        val dbAbout = province.about?.trim()
        if (!dbAbout.isNullOrBlank() && dbAbout.contains("\n\n")) {
            return dbAbout
        }
        return aboutBySlug[province.slug]
            ?: dbAbout?.takeIf { it.isNotBlank() }
            ?: "${province.name} is one of Indonesia's distinctive provinces offering natural beauty, historic landmarks, and culinary heritage.\n\nSituated within the Indonesian archipelago, the region connects coastal gateways, highlands, and centuries-old local traditions.\n\nLocal communities preserve traditional music, woven textiles, ceremonial arts, and signature regional dishes."
    }
}
