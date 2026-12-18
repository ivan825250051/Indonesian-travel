-- ============================================================================
-- INDONESIAN TRAVEL - UPDATE V2 (PUBLIC PROFILE RPC, 38 LOGO & ABOUT PROVINSI, 6 FOTO DESTINASI)
-- Jalankan script ini di Supabase Dashboard -> SQL Editor -> New Query -> Run
-- Bersifat idempoten (aman dijalankan ulang berkali-kali).
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. RPC PROFIL PUBLIK (Agar user lain bisa melihat statistik Travelled/Planned/Wishlist & Grafik)
-- ----------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.get_public_profile_summary(p_user_id UUID)
RETURNS TABLE (
  travelled_count BIGINT,
  planned_count BIGINT,
  wishlist_count BIGINT
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT
    (SELECT COUNT(*) FROM public.trips
     WHERE user_id = p_user_id AND status = 'completed') AS travelled_count,
    (SELECT COUNT(*) FROM public.trips
     WHERE user_id = p_user_id
       AND status IN ('scheduled', 'waiting_for_payment', 'processing', 'preparing', 'on_the_way', 'at_the_inn')) AS planned_count,
    (SELECT COUNT(*) FROM public.wishlists
     WHERE user_id = p_user_id) AS wishlist_count;
$$;

CREATE OR REPLACE FUNCTION public.get_public_travel_statistics(p_user_id UUID, p_year INTEGER)
RETURNS TABLE (
  month_num INTEGER,
  month_label TEXT,
  travel_count BIGINT
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  WITH months AS (
    SELECT
      m AS month_num,
      (ARRAY['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'])[m] AS month_label
    FROM generate_series(1, 12) AS m
  )
  SELECT
    months.month_num,
    months.month_label,
    COUNT(t.id) AS travel_count
  FROM months
  LEFT JOIN public.trips t
    ON t.user_id = p_user_id
   AND t.status = 'completed'
   AND EXTRACT(YEAR FROM COALESCE(t.completed_date, t.booked_date))::INTEGER = p_year
   AND EXTRACT(MONTH FROM COALESCE(t.completed_date, t.booked_date))::INTEGER = months.month_num
  GROUP BY months.month_num, months.month_label
  ORDER BY months.month_num;
$$;

GRANT EXECUTE ON FUNCTION public.get_public_profile_summary(UUID) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.get_public_travel_statistics(UUID, INTEGER) TO anon, authenticated;

-- ----------------------------------------------------------------------------
-- 2. UPDATE 38 LOGO PNG PROVINSI (coat_of_arms_url) & TEKS ABOUT 3 PARAGRAF
-- ----------------------------------------------------------------------------
UPDATE public.provinces AS p
SET
  coat_of_arms_url = COALESCE(NULLIF(TRIM(p.coat_of_arms_url), ''), v.coat_url),
  about = v.about_text
FROM (VALUES
  (
    'dki-jakarta',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/eb/Coat_of_arms_of_Jakarta.svg/250px-Coat_of_arms_of_Jakarta.svg.png',
    'DKI Jakarta is the capital city of Indonesia and is the center of government, business and the country''s economy. Jakarta is the largest city in Indonesia, located on the west coast of Java Island, with status as a special region that is not included in other provinces.' || E'\n\n' ||
    'Jakarta is a multicultural city with great influence from various ethnic groups and cultures in Indonesia. Many immigrants come from other regions, making Jakarta a cultural melting pot.' || E'\n\n' ||
    'The Betawi tribe is the original tribe of Jakarta, but Jakarta is also inhabited by various tribes from all over Indonesia, such as Javanese, Sundanese, Minangkabau, and others.'
  ),
  (
    'banten',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/52/Coat_of_arms_of_Banten.svg/250px-Coat_of_arms_of_Banten.svg.png',
    'Banten occupies the westernmost peninsula of Java Island, bordered by the Sunda Strait to the west and DKI Jakarta to the east. Anchored by its capital Serang and coastal gateways such as Anyer and Carita, the province links Java''s western shores with Sumatra.' || E'\n\n' ||
    'Historically the heartland of the 16th-century Banten Sultanate, the region blends royal maritime ruins, colonial fortresses, and lush conservation forests inside UNESCO-listed Ujung Kulon National Park.' || E'\n\n' ||
    'Banten is home to indigenous Sundanese-Bantenese communities as well as the Baduy people who preserve ancestral customs in the Kendeng highlands alongside Javanese coastal settlers.'
  ),
  (
    'west-java',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/99/Coat_of_arms_of_West_Java.svg/250px-Coat_of_arms_of_West_Java.svg.png',
    'West Java spans fertile volcanic highlands and scenic coastlines across the western third of Java, with Bandung as its elevated cultural capital surrounded by tea plantations and mist-covered calderas.' || E'\n\n' ||
    'Often called Tanah Pasundan, the province balances heritage sites, botanical gardens, and modern creative districts with iconic craters including Tangkuban Perahu and Kawah Putih.' || E'\n\n' ||
    'The Sundanese people form the majority population of West Java, renowned for angklung bamboo music, degung ensembles, Cirebonese coastal batik, and fresh highland culinary traditions.'
  ),
  (
    'central-java',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bd/Coat_of_arms_of_Central_Java.svg/250px-Coat_of_arms_of_Central_Java.svg.png',
    'Central Java lies at the geographical and historical core of Java Island, stretching from the rugged Dieng Plateau and Mount Merapi slopes to calm Java Sea harbors around its capital Semarang.' || E'\n\n' ||
    'Celebrated as a cradle of ancient civilizations, Central Java preserves monumental stone temples including Borobudur and Prambanan border sanctuaries alongside Solo and Semarang''s heritage quarters.' || E'\n\n' ||
    'The Javanese people shape the province''s refined etiquette, shadow puppetry (wayang kulit), gamelan orchestras, and intricate Solo and Pekalongan batik craftspeople.'
  ),
  (
    'special-region-of-yogyakarta',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b8/Coat_of_arms_of_Yogyakarta.svg/250px-Coat_of_arms_of_Yogyakarta.svg.png',
    'The Special Region of Yogyakarta sits on the southern coast of central Java facing the Indian Ocean, governed by its living Sultanate charter and vibrant university neighborhoods.' || E'\n\n' ||
    'Renowned nationwide as Kota Pelajar and Kota Budaya, Yogyakarta unites royal palace complexes, limestone Karst caves in Gunungkidul, and the scenic Malioboro promenade beneath Mount Merapi.' || E'\n\n' ||
    'Javanese court artisans and scholars preserve classical dance, wayang performance, silver smithing in Kotagede, and sweet spiced specialties led by Gudeg.'
  ),
  (
    'east-java',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/74/Coat_of_arms_of_East_Java.svg/250px-Coat_of_arms_of_East_Java.svg.png',
    'East Java spans the eastern section of Java plus Madura Island, anchored by Indonesia''s second-largest metropolis Surabaya and dramatic volcanic chains across Tengger and Ijen highlands.' || E'\n\n' ||
    'From Majapahit archaeological remains in Trowulan to sunrise panoramas over Mount Bromo and rare nocturnal blue fire in Kawah Ijen, the province offers striking geological diversity.' || E'\n\n' ||
    'Javanese communities live alongside the Madurese people of Madura Strait, the Tenggerese highland guardians of Bromo, and the Osing people of Banyuwangi.'
  ),
  (
    'aceh',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/41/Coat_of_arms_of_Aceh.svg/250px-Coat_of_arms_of_Aceh.svg.png',
    'Aceh sits at the northwestern tip of Sumatra Island overlooking the Andaman Sea and Indian Ocean, with Banda Aceh serving as Indonesia''s westernmost gateway.' || E'\n\n' ||
    'Historically known as Serambi Mekah, the province blends Baiturrahman Grand Mosque heritage, Sabang''s Kilometer Zero cliffs, and clear coral reefs around Weh Island.' || E'\n\n' ||
    'Acehnese coastal residents share the province with Gayo coffee highlands communities, Alas valley clans, Kluet, Tamiang, and Simeulue islanders.'
  ),
  (
    'north-sumatra',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c8/Coat_of_arms_of_North_Sumatra.svg/250px-Coat_of_arms_of_North_Sumatra.svg.png',
    'North Sumatra stretches from the Malacca Strait to the Indian Ocean with Medan as its lively metropolis and highland valleys cradling Lake Toba—the largest volcanic lake on Earth.' || E'\n\n' ||
    'The province combines historic sultanate landmarks, orangutan rainforest conservation in Bukit Lawang, and volcanic islands including Samosir rising from Lake Toba.' || E'\n\n' ||
    'Batak groups (Toba, Karo, Simalungun, Pakpak, Mandailing, Angkola), Deli Malays, Nias islanders, Javanese, and Peranakan communities shape its vibrant mosaic.'
  ),
  (
    'west-sumatra',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/56/Coat_of_arms_West_Sumatera.png/250px-Coat_of_arms_West_Sumatera.png',
    'West Sumatra traces the scenic Bukit Barisan mountain spine along Sumatra''s western coast, anchored by Padang and the highland market city of Bukittinggi.' || E'\n\n' ||
    'Famous for sweeping rice terraces, volcanic crater lakes like Maninjau and Singkarak, steep Harau Valley canyons, and Mentawai surfing reefs, the landscape rewards slow overland exploration.' || E'\n\n' ||
    'The matrilineal Minangkabau people and Mentawai archipelago clans preserve Rumah Gadang horn-roofed halls, Silat traditions, and globally beloved Rendang cuisine.'
  ),
  (
    'riau',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0b/Coat_of_arms_of_Riau.svg/250px-Coat_of_arms_of_Riau.svg.png',
    'Riau spans eastern Sumatra''s broad river basins and peatland forests facing the Strait of Malacca, with Pekanbaru as its commercial heart along the Siak River.' || E'\n\n' ||
    'Its history reflects classical Malay maritime sultanates, preserved in the Siak Sri Indrapura Palace and ancient Muara Takus brick stupas set inside misty riverside groves.' || E'\n\n' ||
    'Riau Malays live alongside Sakai, Talang Mamak, Akit, and Bonai indigenous groups, plus Minangkabau, Batak, and Bugis trading communities.'
  ),
  (
    'jambi',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ca/Logo_Resmi_Provinsi_Jambi.png/250px-Logo_Resmi_Provinsi_Jambi.png',
    'Jambi stretches across central-eastern Sumatra from the towering volcanic peak of Mount Kerinci down to wide Batanghari river plains around Jambi City.' || E'\n\n' ||
    'The province safeguards Indonesia''s largest brick temple complex at Muaro Jambi alongside pristine Kerinci rainforests, mist-drenched Lake Kaco, and emerald highland tea estates.' || E'\n\n' ||
    'Jambi Malays, Kerinci valley communities, and nomadic Kubu (Orang Rimba) forest guardians maintain deep oral folklore, songket weaving, and riverine culinary customs.'
  ),
  (
    'bengkulu',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/54/Coat_of_arms_of_Bengkulu.svg/250px-Coat_of_arms_of_Bengkulu.svg.png',
    'Bengkulu hugs the southwestern Indian Ocean coastline of Sumatra, framed by steep Bukit Barisan cloud forests and long black-sand and golden surf beaches.' || E'\n\n' ||
    'Once a British East India Company trading outpost anchored by 18th-century Fort Marlborough, Bengkulu is also famed botanically as habitat of the giant Rafflesia arnoldii bloom.' || E'\n\n' ||
    'The Rejang, Serawai, Lembak, and Enggano islander communities enrich the province with Dol drum festivals, bespoke besurek calligraphy batik, and coastal seafood.'
  ),
  (
    'south-sumatra',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/45/Coat_of_arms_of_South_Sumatra.svg/250px-Coat_of_arms_of_South_Sumatra.svg.png',
    'South Sumatra spreads across lowland marshes and fertile foothills drained by the mighty Musi River, centered on Palembang—one of Southeast Asia''s oldest maritime capitals.' || E'\n\n' ||
    'Echoes of the ancient Sriwijaya kingdom meet landmark Ampera Bridge piers, tranquil pagoda shrines on Kemaro Island, and Pagaralam highland megaliths.' || E'\n\n' ||
    'Palembang Malays, Komering, Ogan, Basemah, and Musi peoples celebrate songket gold-thread textiles, wooden perahu crafts, and tangy cuko fishcake dishes like Pempek.'
  ),
  (
    'lampung',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f0/Coat_of_arms_of_Lampung.svg/250px-Coat_of_arms_of_Lampung.svg.png',
    'Lampung forms the southern gateway of Sumatra Island directly facing the Sunda Strait, centered on Bandar Lampung and scenic bays lined with tropical offshore islets.' || E'\n\n' ||
    'Renowned for marine parks around Pahawang Island, dolphin-rich Kiluan Bay, Way Kambas elephant sanctuary, and views toward Krakatau volcanoes, Lampung bridges urban convenience with wilderness.' || E'\n\n' ||
    'The indigenous Lampung Saibatin and Pepadun clans are celebrated for ceremonial Tapis embroidered textiles, wooden tower architecture, and roasted maritime flavors.'
  ),
  (
    'bangka-belitung',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/0/08/Coat_of_arms_of_Bangka_Belitung_Islands.svg/250px-Coat_of_arms_of_Bangka_Belitung_Islands.svg.png',
    'The Bangka Belitung Islands form an archipelago province off Sumatra''s southeastern coast, famous for tranquil pale-sand coves punctuated by monumental coastal granite boulders.' || E'\n\n' ||
    'Separated from Sumatra by the Bangka Strait, islands like Belitung, Lengkuas, and Leebong offer glassy waters, coral snorkeling spots, and historic colonial lighthouses.' || E'\n\n' ||
    'Bangka and Belitung Malays share island towns with long-established Hakka Chinese communities, resulting in distinctive kopitiam coffee heritage and flavorful seafood stews.'
  ),
  (
    'riau-islands',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/54/Coat_of_arms_of_Riau_Islands.svg/250px-Coat_of_arms_of_Riau_Islands.svg.png',
    'The Riau Islands span over 1,700 islands scattered from the South China Sea down to the Singapore Strait, anchored by Batam, Bintan, and historic Tanjungpinang capital.' || E'\n\n' ||
    'Visitors move easily between tranquil resort lagoons in Lagoi Bay, Anambas granite coves, and classical Malay manuscript shrines on Penyengat Island.' || E'\n\n' ||
    'Riau Malays and Orang Laut seafaring communities uphold classical Gurindam poetry, traditional boat-building, and spiced gonggong sea snail delicacies.'
  ),
  (
    'west-kalimantan',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5d/Coat_of_arms_of_West_Kalimantan.svg/250px-Coat_of_arms_of_West_Kalimantan.svg.png',
    'West Kalimantan covers western Indonesian Borneo, uniquely crossed by the Equator at its capital Pontianak where the vast Kapuas River winds more than 1,100 kilometers to the sea.' || E'\n\n' ||
    'Its landscape transitions from waterfront floating piers and Khatulistiwa monuments to emerald Sentarum wetlands and dramatic mountain monoliths around Kelam Hill.' || E'\n\n' ||
    'Dayak longhouse clans (including Iban, Kanayatn, and Kantu''), Pontianak Malays, and Chinese-Indonesian communities co-create river festivals, ikat weaving, and herbal dishes.'
  ),
  (
    'east-kalimantan',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bc/Coat_of_arms_of_East_Kalimantan.svg/250px-Coat_of_arms_of_East_Kalimantan.svg.png',
    'East Kalimantan overlooks the Makassar Strait across eastern Borneo, anchored by coastal oil port Balikpapan, riverfront Samarinda, and the planned future capital site Nusantara.' || E'\n\n' ||
    'Offshore in Berau lies the Derawan archipelago—where stingless jellyfish lakes in Kakaban meet green sea turtle reefs in Sangalaki and serene karst caves inland.' || E'\n\n' ||
    'Kutai Malays, Dayak Kenyah and Bahau tribes, Benuaq artisans, and coastal Bugis mariners maintain beaded crafts, hornbill dances, and freshwater river cuisine.'
  ),
  (
    'south-kalimantan',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a6/Coat_of_arms_of_South_Kalimantan.svg/250px-Coat_of_arms_of_South_Kalimantan.svg.png',
    'South Kalimantan occupies southeastern Borneo around the Barito River delta and capital Banjarbaru near historic canal city Banjarmasin, known across Indonesia as the City of a Thousand Rivers.' || E'\n\n' ||
    'Travelers wake before dawn for wooden klotok boat markets at Lok Baintan, trek Meratus bamboo rafting gorges, and visit traditional diamond-polishing workshops in Martapura.' || E'\n\n' ||
    'The Banjar people share highland foothills with Dayak Meratus communities, renowned for sasirangan tie-dyed fabrics and comforting spiced Soto Banjar broth.'
  ),
  (
    'central-kalimantan',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4e/Coat_of_arms_of_Central_Kalimantan.svg/250px-Coat_of_arms_of_Central_Kalimantan.svg.png',
    'Central Kalimantan stretches across southern Borneo''s blackwater peatlands and winding rivers centered on Palangka Raya, surrounded by dense tropical dipterocarp canopy.' || E'\n\n' ||
    'Its global conservation jewel is Tanjung Puting National Park, where wooden houseboats glide past proboscis monkeys toward wild Bornean orangutan feeding sanctuaries.' || E'\n\n' ||
    'The Dayak Ngaju, Ot Danum, Ma''anyan, and Bakumpai peoples uphold Sandung heritage architecture, rattan basketry, and harmonious Kaharingan river philosophy.'
  ),
  (
    'north-kalimantan',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/2/21/Coat_of_arms_of_North_Kalimantan_%282021_version%29.svg/250px-Coat_of_arms_of_North_Kalimantan_%282021_version%29.svg.png',
    'North Kalimantan forms the northernmost province of Indonesian Borneo along the border with Sabah and Sarawak, linked by river highways radiating out from Tanjung Selor and Tarakan Island.' || E'\n\n' ||
    'Much of its interior remains cloaked in misty wilderness inside Kayan Mentarang National Park, revealing untouched mountain waterfalls, orchid valleys, and emerald river rapids.' || E'\n\n' ||
    'Tidung coastal Malays and highland Dayak Lundayeh, Kenyah, and Kayan communities sustain intricate wooden carving, beaded heirlooms, and salt-pan agriculture.'
  ),
  (
    'gorontalo',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/0/01/Coat_of_arms_of_Gorontalo.svg/250px-Coat_of_arms_of_Gorontalo.svg.png',
    'Gorontalo stretches across northern Sulawesi''s narrow peninsula between the Celebes Sea and Tomini Gulf, offering calm bays free from heavy crowds around Gorontalo City.' || E'\n\n' ||
    'Divers admire rare Salvador Dali sponge corals at Olele Marine Park, watch gentle whale sharks near Botubarani village, and climb 16th-century Otanaha fortress walls.' || E'\n\n' ||
    'The Gorontalese (Hulontalo) and Bajo sea-nomad communities preserve Karawo hand-embroidered textiles, traditional lute music, and spiced corn soup Binte Biluhuta.'
  ),
  (
    'west-sulawesi',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/8/89/Coat_of_arms_of_West_Sulawesi.svg/250px-Coat_of_arms_of_West_Sulawesi.svg.png',
    'West Sulawesi borders the Makassar Strait along western Sulawesi, centered in coastal Mamuju with steep misty mountain ridges rising straight behind coconut-fringed bays.' || E'\n\n' ||
    'Its scenic terrain unites coral islets like Karampuang with remote highland coffee terraces and dramatic canyon waterfalls across Polewali Mandar and Mamasa.' || E'\n\n' ||
    'The Mandar mariners—celebrated across the archipelago for swift Sandeq outrigger sailboats—live alongside Mamasa Toraja highland weavers and Bugis traders.'
  ),
  (
    'central-sulawesi',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/46/Coat_of_arms_of_Central_Sulawesi.svg/250px-Coat_of_arms_of_Central_Sulawesi.svg.png',
    'Central Sulawesi covers the K-shaped heart of Sulawesi Island, anchored by Palu Bay in the west and stretching east toward tranquil Luwuk coastlines and Tomini Gulf.' || E'\n\n' ||
    'The province preserves ancient stone megaliths inside Lore Lindu National Park alongside the isolated volcanic and coral atolls of the Togean Islands.' || E'\n\n' ||
    'Kaili, Pamona, Mori, Banggai, and Saluan peoples uphold bark-cloth craftsmanship, bamboo music ensembles, and flavorful smoked reef specialties.'
  ),
  (
    'north-sulawesi',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/6/68/Coat_of_arms_of_North_Sulawesi.svg/250px-Coat_of_arms_of_North_Sulawesi.svg.png',
    'North Sulawesi crowns the northern arm of Sulawesi facing the Pacific frontier, centered in seaside Manado with dramatic green volcanoes ringing the Tomohon highlands.' || E'\n\n' ||
    'World-famous for vertical coral drop-offs in Bunaken Marine Park and rare dwarf tarsiers inside Tangkoko forest, it connects underwater adventure with cool crater lakes.' || E'\n\n' ||
    'The Minahasa, Sangihe, Talaud, and Bolaang Mongondow communities are famed across Indonesia for brass and kolintang orchestras, celebratory harvests, and bold aromatic cooking.'
  ),
  (
    'southeast-sulawesi',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/3/31/Coat_of_arms_of_Southeast_Sulawesi.svg/250px-Coat_of_arms_of_Southeast_Sulawesi.svg.png',
    'Southeast Sulawesi extends across Sulawesi''s southeastern peninsula and surrounding islands centered on Kendari, flanked by emerald straits and historic stone citadels in Baubau.' || E'\n\n' ||
    'The province is home to Wakatobi National Park inside the Coral Triangle alongside Buton Island''s fortified palace walls—one of the largest stone fortresses on Earth.' || E'\n\n' ||
    'Tolaki, Butonese, Muna, Moronene, and Bajo stilt-village communities uphold intricate tenun weaving, traditional maritime navigation, and coastal grilled fish culture.'
  ),
  (
    'south-sulawesi',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/6/67/Coat_of_arms_of_South_Sulawesi.svg/250px-Coat_of_arms_of_South_Sulawesi.svg.png',
    'South Sulawesi commands the southwestern peninsula of Sulawesi Island from historic trading port Makassar northward through towering limestone karsts into misty central highlands.' || E'\n\n' ||
    'The province stretches from Fort Rotterdam and Rammang-Rammang karst caves up to the dramatic boat-roofed ancestral villages of Tana Toraja.' || E'\n\n' ||
    'Bugis and Makassarese shipbuilders—creators of the iconic Pinisi schooner—live alongside Torajan woodcarvers and Konjo weavers in rich culinary hubs famed for Coto Makassar.'
  ),
  (
    'papua',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/98/Coat_of_arms_of_Papua_2.svg/250px-Coat_of_arms_of_Papua_2.svg.png',
    'Papua Province encompasses Indonesia''s northeastern Pacific coast around its capital Jayapura, Biak coral reefs, and Cenderawasih archipelago bays overlooking vast mountain ranges.' || E'\n\n' ||
    'Framed by the Cyclops Mountains dropping directly into island-dotted Lake Sentani, the province blends Pacific shoreline vistas with highland lake festivals.' || E'\n\n' ||
    'Sentani, Biak, Tabi, and Saireri indigenous clans sustain intricate bark paintings, noken knotted bags, carved war canoes, and sago culinary heritage.'
  ),
  (
    'west-papua',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/d/de/Coat_of_arms_of_West_Papua.svg/250px-Coat_of_arms_of_West_Papua.svg.png',
    'West Papua spans the rugged Bird''s Head Peninsula and Bomberai bays around its capital Manokwari, carpeted by untouched lowland rainforests meeting calm blue gulfs.' || E'\n\n' ||
    'Famed for whale sharks swimming off Kwatisore, misty Arfak cloud forests bursting with birds of paradise, and clear coastal caves, it ranks high for eco-adventure.' || E'\n\n' ||
    'Arfak, Hatam, Sebyar, and Fakfak communities uphold highlander stone craftsmanship, nutmeg groves, and ancestral reef stewardship traditions.'
  ),
  (
    'central-papua',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/96/Lambang_Papua_Tengah.png/250px-Lambang_Papua_Tengah.png',
    'Central Papua links the sunlit beaches of Nabire along Cenderawasih Bay upward through dense jungle canyons toward Indonesia''s highest glacier-capped summit, Puncak Jaya.' || E'\n\n' ||
    'The province brings together calm year-round whale shark marine sanctuaries, dramatic river gorges in Mimika, and misty high-altitude lakes in Paniai.' || E'\n\n' ||
    'Mee, Moni, Amungme, and Kamoro communities preserve extraordinary wood-carving totems, woven noken baskets, and sweet potato roasting pits.'
  ),
  (
    'highland-papua',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/2/27/Lambang_Papua_Pegunungan.svg/250px-Lambang_Papua_Pegunungan.svg.png',
    'Highland Papua is Indonesia''s only landlocked province, nestled across fertile highland valleys centered on Wamena inside the towering Jayawijaya mountain spine.' || E'\n\n' ||
    'Dramatic limestone cliffs enclose the emerald Baliem Valley where morning mist drifts over terraced sweet potato gardens and crystal mountain streams.' || E'\n\n' ||
    'The Dani, Lani, Yali, Nduga, and Hubula highland peoples gather annually at the Baliem Valley Cultural Festival to share music, dance, and barapen stone-cooked feasts.'
  ),
  (
    'south-papua',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/a/aa/Logo_Papua_Selatan.png/250px-Logo_Papua_Selatan.png',
    'South Papua spreads across Indonesia''s southeasternmost frontier around coastal town Merauke, shaped by wide monsoon rivers, winding mangroves, and expansive savannas.' || E'\n\n' ||
    'Renowned for Wasur National Park''s birding wetlands, towering orange musamus termite spires, and Indonesia''s easternmost dawn at Sota border post.' || E'\n\n' ||
    'The Marind, Asmat, Muyu, and Mandobo peoples are celebrated worldwide—especially Asmat woodcarvers—for expressive shields, carved bisj poles, and sago stewardship.'
  ),
  (
    'southwest-papua',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/97/Logo_Papua_Barat_Daya1.png/250px-Logo_Papua_Barat_Daya1.png',
    'Southwest Papua forms the western gateway of Papua anchored by coastal port city Sorong and stretching directly out across the limestone archipelago of Raja Ampat.' || E'\n\n' ||
    'Home to iconic Piaynemo and Wayag karst viewpoints, turquoise lagoons, and hidden jellyfish coves, its waters protect the richest coral biodiversity recorded anywhere.' || E'\n\n' ||
    'Moi, Maybrat, Tehit, and Raja Ampat Ma''ya clans sustain traditional sasi marine conservation laws alongside vibrant drum dances and grilled fresh seafood.'
  ),
  (
    'bali',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ee/Official_seal_of_the_Province_of_Bali.png/250px-Official_seal_of_the_Province_of_Bali.png',
    'Bali sits just east of Java across the Bali Strait, anchored by cultural capital Denpasar, terraced emerald hills around Ubud, and dramatic volcanic peaks led by Mount Agung.' || E'\n\n' ||
    'Known globally as the Island of the Gods, Bali unites centuries-old cliff temples like Uluwatu and Tanah Lot, sacred water palaces, and renowned surfing coastlines.' || E'\n\n' ||
    'The Balinese and Bali Aga highland communities weave Subak irrigation harmony, daily floral offerings, intricate gamelan dance dramas, and spiced feasts such as Ayam Betutu.'
  ),
  (
    'east-nusa-tenggara',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e9/Coat_of_Arms_of_East_Nusa_Tenggara_NEW.png/250px-Coat_of_Arms_of_East_Nusa_Tenggara_NEW.png',
    'East Nusa Tenggara spans more than 500 sun-drenched volcanic and coral islands across eastern Lesser Sunda, including Flores, Sumba, Timor, Alor, and Komodo waters.' || E'\n\n' ||
    'Framed by Padar Island''s tri-bay ridges, the tri-colored crater lakes of Kelimutu, Sumba waterfalls, and Labuan Bajo sailing routes, its terrain feels cinematic.' || E'\n\n' ||
    'Manggarai, Sumbanese, Atoni, Lamaholot, and Sabu communities guard wild Komodo dragons alongside hand-spun ikat weavings, caci whip dances, and megalithic stone villages.'
  ),
  (
    'west-nusa-tenggara',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/51/Coat_of_arms_of_West_Nusa_Tenggara.svg/250px-Coat_of_arms_of_West_Nusa_Tenggara.svg.png',
    'West Nusa Tenggara centers on the twin islands of Lombok and Sumbawa east of Bali, governed from Mataram beneath the brooding volcanic silhouette of Mount Rinjani.' || E'\n\n' ||
    'Travelers move effortlessly from powdery coral sands on Gili Trawangan and Gili Air to crater lake hikes at Segara Anak and world-class surf waves in Mandalika and Lakey Peak.' || E'\n\n' ||
    'The Sasak people of Lombok along with Samawa and Mbojo communities of Sumbawa celebrate woven Songket cloth, Peresean traditions, and fiery Ayam Taliwang.'
  ),
  (
    'maluku',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/3/39/Coat_of_arms_of_Maluku.svg/250px-Coat_of_arms_of_Maluku.svg.png',
    'Maluku encompasses the storied central and southern Spice Islands scattered across deep Banda and Seram seas, anchored by harbor capital Ambon.' || E'\n\n' ||
    'Famed globally for Banda Neira''s nutmeg groves and colonial sea forts beneath Mount Api, calm turquoise lagoons on Ora Beach, and ultra-fine sands in Kei Islands.' || E'\n\n' ||
    'Ambonese, Bandanese, Kei, and Tanimbar peoples unite Indonesia''s celebrated City of Music heritage with pela-gandong kinship bonds and sago-spice cuisine.'
  ),
  (
    'north-maluku',
    'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/73/Coat_of_arms_of_North_Maluku.svg/250px-Coat_of_arms_of_North_Maluku.svg.png',
    'North Maluku forms the northern Spice Islands archipelago crowned by twin conical volcanic islands of Ternate and Tidore rising dramatically out of the Halmahera Sea.' || E'\n\n' ||
    'Historic clove sultanates, misty crater lakes like Tolire, black volcanic sands, and untouched coral lagoons across Morotai and Halmahera define its rugged charm.' || E'\n\n' ||
    'Ternate, Tidore, Tobelo, and Halmahera communities uphold centuries-old sultanate traditions, maritime craftsmanship, and fragrant nutmeg-infused dishes.'
  )
) AS v(slug, coat_url, about_text)
WHERE p.slug = v.slug;

-- ----------------------------------------------------------------------------
-- 3. BEDAKAN THUMBNAIL BOROBUDUR DARI MOUNT BROMO & BERSIHKAN URL RUSAK
-- ----------------------------------------------------------------------------
UPDATE public.destinations
SET thumbnail_url = 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80'
WHERE slug = 'borobudur-temple';

UPDATE public.destination_images di
SET image_url = 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80'
FROM public.destinations d
WHERE di.destination_id = d.id
  AND d.slug = 'borobudur-temple'
  AND di.layout_slot = 1
  AND di.image_url LIKE '%1588668214407-6ea9a6d8c272%';

UPDATE public.destination_images di
SET image_url = 'https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80'
FROM public.destinations d
WHERE di.destination_id = d.id
  AND d.slug = 'borobudur-temple'
  AND di.layout_slot = 2
  AND di.image_url LIKE '%1596402184320-417e7178b2cd%';

-- ----------------------------------------------------------------------------
-- 4. LENGKAPI 6 FOTO BERBEDA (layout_slot 1..6) UNTUK SETIAP DESTINASI
-- ----------------------------------------------------------------------------
-- Slot 1..6 kurasi khusus destinasi populer utama
WITH custom_gallery (dest_slug, slot, url) AS (
  VALUES
    ('borobudur-temple', 1, 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80'),
    ('borobudur-temple', 2, 'https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=900&q=80'),
    ('borobudur-temple', 3, 'https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80'),
    ('borobudur-temple', 4, 'https://images.unsplash.com/photo-1596422846543-75c6fc197f07?auto=format&fit=crop&w=900&q=80'),
    ('borobudur-temple', 5, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80'),
    ('borobudur-temple', 6, 'https://images.unsplash.com/photo-1583417319070-4a69db38a482?auto=format&fit=crop&w=900&q=80'),
    ('mount-bromo', 1, 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80'),
    ('mount-bromo', 2, 'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80'),
    ('mount-bromo', 3, 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80'),
    ('mount-bromo', 4, 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80'),
    ('mount-bromo', 5, 'https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=900&q=80'),
    ('mount-bromo', 6, 'https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=900&q=80'),
    ('king-ampat', 1, 'https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80'),
    ('king-ampat', 2, 'https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=900&q=80'),
    ('king-ampat', 3, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80'),
    ('king-ampat', 4, 'https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?auto=format&fit=crop&w=900&q=80'),
    ('king-ampat', 5, 'https://images.unsplash.com/photo-1573790387438-4da905039392?auto=format&fit=crop&w=900&q=80'),
    ('king-ampat', 6, 'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80'),
    ('toba-lake', 1, 'https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80'),
    ('toba-lake', 2, 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80'),
    ('toba-lake', 3, 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80'),
    ('toba-lake', 4, 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=900&q=80'),
    ('toba-lake', 5, 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80'),
    ('toba-lake', 6, 'https://images.unsplash.com/photo-1546484475-7f7bd55792da?auto=format&fit=crop&w=900&q=80'),
    ('ubud', 1, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80'),
    ('ubud', 2, 'https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80'),
    ('ubud', 3, 'https://images.unsplash.com/photo-1539367628448-4bc5c9d171c8?auto=format&fit=crop&w=900&q=80'),
    ('ubud', 4, 'https://images.unsplash.com/photo-1552733407-5d5c46c3bb3b?auto=format&fit=crop&w=900&q=80'),
    ('ubud', 5, 'https://images.unsplash.com/photo-1537953773345-d172ccf13cf1?auto=format&fit=crop&w=900&q=80'),
    ('ubud', 6, 'https://images.unsplash.com/photo-1577717903315-1691ae25ab3f?auto=format&fit=crop&w=900&q=80')
)
INSERT INTO public.destination_images (destination_id, image_url, layout_slot, caption)
SELECT d.id, cg.url, cg.slot, d.name
FROM public.destinations d
JOIN custom_gallery cg ON d.slug = cg.dest_slug
WHERE NOT EXISTS (
  SELECT 1 FROM public.destination_images di
  WHERE di.destination_id = d.id AND di.layout_slot = cg.slot
);

-- Pastikan SELURUH destinasi lain di tabel public.destinations memiliki lengkap 6 slot gambar berbeda
DO $$
DECLARE
  v_dest RECORD;
  v_slot SMALLINT;
  v_pool TEXT[] := ARRAY[
    'https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1539367628448-4bc5c9d171c8?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1552733407-5d5c46c3bb3b?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1573790387438-4da905039392?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1537953773345-d172ccf13cf1?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1546484475-7f7bd55792da?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1577717903315-1691ae25ab3f?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1583417319070-4a69db38a482?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=900&q=80',
    'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80'
  ];
  v_candidate TEXT;
  v_pool_len INTEGER := array_length(v_pool, 1);
  v_idx INTEGER;
  v_photo_key TEXT;
BEGIN
  FOR v_dest IN SELECT id, slug, name, thumbnail_url FROM public.destinations LOOP
    FOR v_slot IN 1..6 LOOP
      IF NOT EXISTS (
        SELECT 1 FROM public.destination_images di
        WHERE di.destination_id = v_dest.id AND di.layout_slot = v_slot
      ) THEN
        v_candidate := NULL;

        IF v_slot = 1 AND COALESCE(TRIM(v_dest.thumbnail_url), '') <> '' THEN
          v_photo_key := regexp_replace(v_dest.thumbnail_url, '^.*/([^/?]+).*$', '\1');
          IF NOT EXISTS (
            SELECT 1 FROM public.destination_images di
            WHERE di.destination_id = v_dest.id
              AND regexp_replace(di.image_url, '^.*/([^/?]+).*$', '\1') = v_photo_key
          ) THEN
            v_candidate := v_dest.thumbnail_url;
          END IF;
        END IF;

        IF v_candidate IS NULL THEN
          FOR i IN 0..(v_pool_len - 1) LOOP
            v_idx := ((abs(hashtext(v_dest.slug)) + v_slot + i) % v_pool_len) + 1;
            v_photo_key := regexp_replace(v_pool[v_idx], '^.*/([^/?]+).*$', '\1');
            IF NOT EXISTS (
              SELECT 1 FROM public.destination_images di
              WHERE di.destination_id = v_dest.id
                AND regexp_replace(di.image_url, '^.*/([^/?]+).*$', '\1') = v_photo_key
            ) THEN
              v_candidate := v_pool[v_idx];
              EXIT;
            END IF;
          END LOOP;
        END IF;

        IF v_candidate IS NOT NULL THEN
          INSERT INTO public.destination_images (destination_id, image_url, layout_slot, caption)
          VALUES (v_dest.id, v_candidate, v_slot, v_dest.name);
        END IF;
      END IF;
    END LOOP;
  END LOOP;
END $$;

COMMIT;
