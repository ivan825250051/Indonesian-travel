-- ============================================================================
-- INDONESIAN TRAVEL - COMPLETE SEED DATA (GAMBAR, KULINER & WISATA 38 PROVINSI)
-- Jalankan script ini di Supabase Dashboard -> SQL Editor -> New Query -> Run
-- Bersifat idempoten (aman dijalankan ulang tanpa duplikasi data).
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. UPDATE COVER IMAGE URL UNTUK 6 KEPULAUAN (Categories di Home)
-- ----------------------------------------------------------------------------
UPDATE public.islands AS i
SET cover_image_url = v.url
FROM (VALUES
  ('java-island', 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80'),
  ('sumatra-island', 'https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80'),
  ('kalimantan-island', 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80'),
  ('sulawesi-island', 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80'),
  ('papua-island', 'https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80'),
  ('nusa-islands', 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80')
) AS v(slug, url)
WHERE i.slug = v.slug
  AND COALESCE(TRIM(i.cover_image_url), '') = '';

-- ----------------------------------------------------------------------------
-- 2. UPDATE BANNER IMAGE URL UNTUK SELURUH 38 PROVINSI
-- ----------------------------------------------------------------------------
UPDATE public.provinces AS p
SET banner_image_url = v.url
FROM (VALUES
  ('dki-jakarta', 'https://images.unsplash.com/photo-1555899434-94d1368aa7af?auto=format&fit=crop&w=1000&q=80'),
  ('banten', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80'),
  ('west-java', 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=1000&q=80'),
  ('central-java', 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=1000&q=80'),
  ('special-region-of-yogyakarta', 'https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=1000&q=80'),
  ('east-java', 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=1000&q=80'),
  ('aceh', 'https://images.unsplash.com/photo-1506929562872-bb421503ef21?auto=format&fit=crop&w=1000&q=80'),
  ('north-sumatra', 'https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1000&q=80'),
  ('west-sumatra', 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1000&q=80'),
  ('riau', 'https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=1000&q=80'),
  ('jambi', 'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1000&q=80'),
  ('bengkulu', 'https://images.unsplash.com/photo-1433086966358-54859d0ed716?auto=format&fit=crop&w=1000&q=80'),
  ('south-sumatra', 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1000&q=80'),
  ('lampung', 'https://images.unsplash.com/photo-1505118380757-91f5f5632de0?auto=format&fit=crop&w=1000&q=80'),
  ('bangka-belitung', 'https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=1000&q=80'),
  ('riau-islands', 'https://images.unsplash.com/photo-1473116763249-2faaef81ccda?auto=format&fit=crop&w=1000&q=80'),
  ('west-kalimantan', 'https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=1000&q=80'),
  ('east-kalimantan', 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=1000&q=80'),
  ('south-kalimantan', 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1000&q=80'),
  ('central-kalimantan', 'https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=1000&q=80'),
  ('north-kalimantan', 'https://images.unsplash.com/photo-1426604966848-d7adac402bff?auto=format&fit=crop&w=1000&q=80'),
  ('gorontalo', 'https://images.unsplash.com/photo-1518837695005-2083093ee35b?auto=format&fit=crop&w=1000&q=80'),
  ('west-sulawesi', 'https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=1000&q=80'),
  ('central-sulawesi', 'https://images.unsplash.com/photo-1499793983690-e29da59ef1c2?auto=format&fit=crop&w=1000&q=80'),
  ('north-sulawesi', 'https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?auto=format&fit=crop&w=1000&q=80'),
  ('southeast-sulawesi', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80'),
  ('south-sulawesi', 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1000&q=80'),
  ('papua', 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1000&q=80'),
  ('west-papua', 'https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=1000&q=80'),
  ('central-papua', 'https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=1000&q=80'),
  ('highland-papua', 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1000&q=80'),
  ('south-papua', 'https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=1000&q=80'),
  ('southwest-papua', 'https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=1000&q=80'),
  ('bali', 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1000&q=80'),
  ('east-nusa-tenggara', 'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=1000&q=80'),
  ('west-nusa-tenggara', 'https://images.unsplash.com/photo-1570789210967-2cac24afeb00?auto=format&fit=crop&w=1000&q=80'),
  ('maluku', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80'),
  ('north-maluku', 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=1000&q=80')
) AS v(slug, url)
WHERE p.slug = v.slug
  AND COALESCE(TRIM(p.banner_image_url), '') = '';

-- ----------------------------------------------------------------------------
-- 3. KULINER KHAS DAERAH (PROVINCE FOODS)
-- ----------------------------------------------------------------------------
INSERT INTO public.province_foods (province_id, name, description, image_url, display_order)
SELECT p.id, f.name, f.description, f.image_url, f.display_order
FROM public.provinces p
JOIN (VALUES
  ('banten', 'Sate Bandeng', 'Deboned milkfish stuffed with spiced grated coconut and grilled over embers.', 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80', 1),
  ('west-java', 'Nasi Liwet Sunda', 'Savory rice cooked with shallots, lemongrass, bay leaves, and salted fish.', 'https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=600&q=80', 1),
  ('west-java', 'Batagor Bandung', 'Crispy fried fish dumplings served with rich spiced peanut sauce.', 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=600&q=80', 2),
  ('special-region-of-yogyakarta', 'Gudeg Jogja', 'Young jackfruit stew slow-cooked in palm sugar and coconut milk.', 'https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=600&q=80', 1),
  ('east-java', 'Rawon Surabaya', 'Deep black beef soup flavored with keluak nuts, served with salted egg.', 'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80', 1),
  ('aceh', 'Mie Aceh', 'Thick spiced yellow noodles stir-fried with beef or seafood and emping.', 'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?auto=format&fit=crop&w=600&q=80', 1),
  ('north-sumatra', 'Soto Medan', 'Aromatic coconut-milk chicken or beef soup with crispy potato perks.', 'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80', 1),
  ('west-sumatra', 'Rendang Minang', 'Slow-braised caramelized beef in rich coconut milk and Minang spices.', 'https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=600&q=80', 1),
  ('south-sumatra', 'Pempek Palembang', 'Savory fishcake served with tangy sweet-spicy cuko vinegar sauce.', 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=600&q=80', 1),
  ('south-kalimantan', 'Soto Banjar', 'Spiced shredded chicken soup with vermicelli and rice cakes.', 'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80', 1),
  ('south-sulawesi', 'Coto Makassar', 'Traditional Makassar spiced beef broth paired with ketupat.', 'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80', 1),
  ('bali', 'Ayam Betutu', 'Balinese whole roasted chicken infused with rich base genep spice paste.', 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80', 1),
  ('west-nusa-tenggara', 'Ayam Taliwang', 'Spicy grilled Lombok young chicken served with plecing kangkung.', 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80', 1),
  ('papua', 'Papeda & Ikan Kuah Kuning', 'Traditional sago porridge paired with turmeric-infused fresh fish soup.', 'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80', 1)
) AS f(prov_slug, name, description, image_url, display_order)
  ON p.slug = f.prov_slug
WHERE NOT EXISTS (
  SELECT 1 FROM public.province_foods pf WHERE pf.province_id = p.id AND pf.name = f.name
);

-- ----------------------------------------------------------------------------
-- 4. LENGKAPI THUMBNAIL DESTINASI EKSISTING + TAMBAH DESTINASI 38 PROVINSI
-- ----------------------------------------------------------------------------
WITH prov AS (SELECT id, slug FROM public.provinces),
dest_seed (
  prov_slug, slug, name, city_or_regency, region_label,
  base_price_usd, is_popular, popular_order, thumbnail_url, google_maps_url, description
) AS (
  VALUES
    -- Update/ensure popular & existing destinations have thumbnail_url
    ('central-java', 'borobudur-temple', 'Borobudur Temple', 'Magelang', 'Central Java', 250.00, TRUE, 1, 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Borobudur+Temple', 'Borobudur is the world''s largest Buddhist temple, built in the 9th century in Magelang, Central Java, featuring nine stacked platforms and 504 Buddha statues.'),
    ('west-papua', 'king-ampat', 'King Ampat', 'Raja Ampat', 'West Papua', 890.00, TRUE, 2, 'https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Raja+Ampat', 'Raja Ampat (King Ampat) is an archipelago of over 1,500 karst islands famed for emerald lagoons and the richest marine biodiversity on Earth.'),
    ('north-sumatra', 'toba-lake', 'Toba Lake', 'Toba', 'North Sumatra', 420.00, TRUE, 3, 'https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Lake+Toba', 'Lake Toba is an extraordinary supervolcanic lake surrounding Samosir Island, offering cool highland breezes and rich Batak heritage.'),
    ('east-java', 'mount-bromo', 'Mount Bromo', 'Probolinggo', 'East Java', 310.00, TRUE, 4, 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Mount+Bromo', 'Mount Bromo stands amidst the vast Tengger Sea of Sand inside Bromo Tengger Semeru National Park, iconic for its golden sunrise views.'),
    ('highland-papua', 'jayawijaya-mountains', 'Jayawijaya Mountains', 'Jayawijaya', 'Highland Papua', 175.00, TRUE, 5, 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Jayawijaya+Mountains', 'The Jayawijaya Mountains form the majestic alpine spine of Papua, home to towering limestone peaks and the Baliem Valley culture.'),
    ('bali', 'ubud', 'Ubud', 'Gianyar', 'Bali', 530.00, TRUE, 6, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Ubud+Bali', 'Ubud is Bali''s cultural upland sanctuary surrounded by emerald rice terraces, sacred monkey forests, royal palaces, and artisan villages.'),
    ('central-java', 'prambanan-temple', 'Prambanan Temple', 'Sleman / Klaten', 'Central Java', 240.00, TRUE, 7, 'https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Prambanan+Temple', 'Prambanan is a 9th-century UNESCO World Heritage Hindu temple compound dedicated to the Trimurti, famous for its soaring stone spires.'),
    ('dki-jakarta', 'national-monument-monas', 'National Monument (Monas)', 'Jakarta Pusat', 'DKI Jakarta', 120.00, FALSE, NULL, 'https://images.unsplash.com/photo-1555899434-94d1368aa7af?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Monas+Jakarta', 'The National Monument (Monas) is a 132-meter tower in Merdeka Square symbolizing Indonesian independence.'),
    ('dki-jakarta', 'jakarta-old-city', 'Jakarta Old City', 'Jakarta Barat', 'DKI Jakarta', 110.00, FALSE, NULL, 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Kota+Tua+Jakarta', 'Jakarta Old City (Kota Tua) preserves historic colonial squares, museums, and vibrant street heritage.'),
    ('dki-jakarta', 'taman-mini-indonesia-indah', 'Taman Mini Indonesia Indah (TMII)', 'Jakarta Timur', 'DKI Jakarta', 130.00, FALSE, NULL, 'https://images.unsplash.com/photo-1596422846543-75c6fc197f07?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=TMII+Jakarta', 'TMII showcases traditional pavilions, costumes, and arts from every Indonesian province.'),
    ('dki-jakarta', 'ancol-dreamland', 'Ancol Dreamland', 'Jakarta Utara', 'DKI Jakarta', 150.00, FALSE, NULL, 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Ancol+Jakarta', 'Ancol Dreamland is Jakarta''s premier waterfront resort and coastal recreation park.'),
    ('west-java', 'tangkuban-perahu', 'Tangkuban Perahu', 'Bandung Barat', 'West Java', 770.00, FALSE, NULL, 'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Tangkuban+Perahu', 'Tangkuban Perahu is a legendary active stratovolcano north of Bandung featuring steaming volcanic craters.'),
    ('north-sumatra', 'samosir', 'Samosir', 'Samosir', 'North Sumatra', 930.00, FALSE, NULL, 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Samosir+Island', 'Samosir is a volcanic island inside Lake Toba celebrated for Batak villages and panoramic lake hills.'),
    -- Tambahan destinasi untuk seluruh provinsi Indonesia lainnya
    ('banten', 'ujung-kulon', 'Ujung Kulon National Park', 'Pandeglang', 'Banten', 290.00, FALSE, NULL, 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Ujung+Kulon+National+Park', 'UNESCO World Heritage rainforest and coastal sanctuary protecting the rare Javan rhinoceros and Peucang Island reefs.'),
    ('west-java', 'kawah-putih', 'Kawah Putih Crater Lake', 'Bandung', 'West Java', 180.00, FALSE, NULL, 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Kawah+Putih+Ciwidey', 'Surreal turquoise-white volcanic crater lake surrounded by misty Patuha pine forests.'),
    ('special-region-of-yogyakarta', 'malioboro-kraton', 'Kraton & Malioboro Heritage', 'Yogyakarta', 'Special Region of Yogyakarta', 160.00, FALSE, NULL, 'https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Kraton+Yogyakarta', 'Historic Sultan''s Palace, Taman Sari water castle, and Yogyakarta''s lively cultural promenade.'),
    ('east-java', 'ijen-crater', 'Ijen Crater Blue Fire', 'Banyuwangi', 'East Java', 280.00, FALSE, NULL, 'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Kawah+Ijen', 'Acidic turquoise volcanic lake famous for its mesmerizing nocturnal blue sulfur flames.'),
    ('aceh', 'sabang-weh-island', 'Sabang & Weh Island', 'Sabang', 'Aceh', 340.00, FALSE, NULL, 'https://images.unsplash.com/photo-1506929562872-bb421503ef21?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Sabang+Weh+Island', 'Indonesia''s westernmost Kilometer Zero landmark paired with crystal-clear Iboih coral reefs.'),
    ('west-sumatra', 'jam-gadang-harau', 'Jam Gadang & Harau Valley', 'Bukittinggi', 'West Sumatra', 260.00, FALSE, NULL, 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Jam+Gadang+Bukittinggi', 'Iconic Bukittinggi clock tower surrounded by dramatic granite canyon walls and waterfalls in Harau Valley.'),
    ('riau', 'siak-palace', 'Siak Sri Indrapura Palace', 'Siak', 'Riau', 190.00, FALSE, NULL, 'https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Istana+Siak', 'Historic Malay-Moorish royal palace overlooking the Siak River.'),
    ('jambi', 'mount-kerinci', 'Mount Kerinci', 'Kerinci', 'Jambi', 310.00, FALSE, NULL, 'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Mount+Kerinci', 'Indonesia''s highest volcano surrounded by tea estates and Lake Gunung Tujuh.'),
    ('bengkulu', 'fort-marlborough', 'Fort Marlborough & Panjang Beach', 'Bengkulu', 'Bengkulu', 170.00, FALSE, NULL, 'https://images.unsplash.com/photo-1433086966358-54859d0ed716?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Fort+Marlborough+Bengkulu', '18th-century coastal fortress overlooking the Indian Ocean coastline.'),
    ('south-sumatra', 'ampera-kemaro', 'Ampera Bridge & Kemaro Island', 'Palembang', 'South Sumatra', 200.00, FALSE, NULL, 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Ampera+Bridge+Palembang', 'Palembang''s iconic Musi River bridge and serene pagoda island.'),
    ('lampung', 'pahawang-way-kambas', 'Pahawang Island & Way Kambas', 'Pesawaran', 'Lampung', 220.00, FALSE, NULL, 'https://images.unsplash.com/photo-1505118380757-91f5f5632de0?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Pahawang+Island+Lampung', 'Snorkeling reefs of Pahawang and Sumatra''s renowned elephant conservation park.'),
    ('bangka-belitung', 'tanjung-tinggi-belitung', 'Tanjung Tinggi Granite Beach', 'Belitung', 'Bangka Belitung', 330.00, FALSE, NULL, 'https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Tanjung+Tinggi+Belitung', 'Crystal-clear turquoise waters framed by giant sculpted coastal granite boulders.'),
    ('riau-islands', 'bintan-lagoi-bay', 'Lagoi Bay & Penyengat Island', 'Bintan', 'Riau Islands', 360.00, FALSE, NULL, 'https://images.unsplash.com/photo-1473116763249-2faaef81ccda?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Lagoi+Bay+Bintan', 'White sandy resorts of Bintan combined with historic Malay royal heritage on Penyengat Island.'),
    ('west-kalimantan', 'equator-monument-pontianak', 'Equator Monument & Kapuas River', 'Pontianak', 'West Kalimantan', 210.00, FALSE, NULL, 'https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Tugu+Khatulistiwa+Pontianak', 'Zero-latitude monument beside Indonesia''s longest river.'),
    ('east-kalimantan', 'derawan-islands', 'Derawan & Kakaban Islands', 'Berau', 'East Kalimantan', 520.00, FALSE, NULL, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Derawan+Island', 'Swim with stingless jellyfish in Kakaban Lake and sea turtles in Derawan''s coral lagoons.'),
    ('south-kalimantan', 'lok-baintan-floating-market', 'Lok Baintan Floating Market', 'Banjar', 'South Kalimantan', 230.00, FALSE, NULL, 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Lok+Baintan+Floating+Market', 'Sunrise wooden boat market trading fresh fruits and traditional delicacies along the Martapura River.'),
    ('central-kalimantan', 'tanjung-puting', 'Tanjung Puting Orangutan Sanctuary', 'Kotawaringin Barat', 'Central Kalimantan', 480.00, FALSE, NULL, 'https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Tanjung+Puting+National+Park', 'Klotok riverboat expeditions into wild Bornean orangutan rainforest habitats.'),
    ('north-kalimantan', 'kayan-mentarang', 'Kayan Mentarang & Tanah Kuning', 'Malinau', 'North Kalimantan', 390.00, FALSE, NULL, 'https://images.unsplash.com/photo-1426604966848-d7adac402bff?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Kayan+Mentarang+National+Park', 'Pristine highland Borneo rainforest and rich Dayak longhouse heritage.'),
    ('gorontalo', 'olele-botubarani', 'Olele Marine Park & Whale Sharks', 'Gorontalo', 'Gorontalo', 370.00, FALSE, NULL, 'https://images.unsplash.com/photo-1518837695005-2083093ee35b?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Olele+Marine+Park', 'Salvador Dali sponge coral gardens and gentle whale shark encounters in Tomini Bay.'),
    ('west-sulawesi', 'karampuang-island', 'Karampuang Island & Mandar Coast', 'Mamuju', 'West Sulawesi', 260.00, FALSE, NULL, 'https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Pulau+Karampuang+Mamuju', 'Serene snorkeling bays and traditional Mandar Sandeq sailing heritage.'),
    ('central-sulawesi', 'togean-islands', 'Togean Islands Marine Paradise', 'Tojo Una-Una', 'Central Sulawesi', 450.00, FALSE, NULL, 'https://images.unsplash.com/photo-1499793983690-e29da59ef1c2?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Togean+Islands', 'Remote coral atolls, overwater wooden cottages, and peaceful emerald lagoons in Tomini Gulf.'),
    ('north-sulawesi', 'bunaken-marine-park', 'Bunaken National Marine Park', 'Manado', 'North Sulawesi', 410.00, FALSE, NULL, 'https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Bunaken+National+Park', 'World-famous vertical coral walls teeming with vibrant reef fish and sea turtles.'),
    ('southeast-sulawesi', 'wakatobi-marine-park', 'Wakatobi National Park', 'Wakatobi', 'Southeast Sulawesi', 560.00, FALSE, NULL, 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Wakatobi+National+Park', 'Global Coral Triangle diving jewel with breathtaking reefs and Bajo stilt villages.'),
    ('south-sulawesi', 'tana-toraja', 'Tana Toraja Highlands', 'Toraja', 'South Sulawesi', 440.00, FALSE, NULL, 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Tana+Toraja', 'Misty highland valleys renowned for boat-roofed Tongkonan houses and cliffside heritage.'),
    ('papua', 'lake-sentani', 'Lake Sentani & Jayapura Hills', 'Jayapura', 'Papua', 380.00, FALSE, NULL, 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Lake+Sentani+Papua', 'Scenic island-dotted lake below the Cyclops Mountains, celebrated for bark painting crafts.'),
    ('central-papua', 'cenderawasih-bay-nabire', 'Cenderawasih Bay Whale Sharks', 'Nabire', 'Central Papua', 640.00, FALSE, NULL, 'https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Cenderawasih+Bay', 'Rare year-round encounters with gentle whale sharks near traditional bagan fishing platforms.'),
    ('south-papua', 'wasur-national-park', 'Wasur National Park', 'Merauke', 'South Papua', 420.00, FALSE, NULL, 'https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Wasur+National+Park', 'Vast savanna wetlands, towering musamus termite mounds, and easternmost sunrise of Indonesia.'),
    ('southwest-papua', 'piaynemo-sorong', 'Piaynemo Karst Viewpoint', 'Raja Ampat / Sorong', 'Southwest Papua', 780.00, FALSE, NULL, 'https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Piaynemo+Raja+Ampat', 'Iconic wooden hilltop deck overlooking star-shaped turquoise karst lagoons.'),
    ('east-nusa-tenggara', 'komodo-labuan-bajo', 'Komodo National Park & Padar', 'Manggarai Barat', 'East Nusa Tenggara', 620.00, FALSE, NULL, 'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Padar+Island+Komodo', 'Sailing past Padar''s tri-bay ridge, Pink Beach, and wild Komodo dragons.'),
    ('west-nusa-tenggara', 'mount-rinjani-gili', 'Mount Rinjani & Gili Islands', 'Lombok', 'West Nusa Tenggara', 450.00, FALSE, NULL, 'https://images.unsplash.com/photo-1570789210967-2cac24afeb00?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Mount+Rinjani+Lombok', 'Lombok''s majestic volcanic crater lake Segara Anak and laid-back coral Gili islands.'),
    ('maluku', 'banda-neira', 'Banda Neira & Ora Beach', 'Maluku Tengah', 'Maluku', 590.00, FALSE, NULL, 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Banda+Neira+Maluku', 'Historic Spice Islands forts beneath Mount Api volcano and crystal-clear lagoons.'),
    ('north-maluku', 'ternate-tidore-maitara', 'Mount Gamalama & Maitara', 'Ternate', 'North Maluku', 470.00, FALSE, NULL, 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=900&q=80', 'https://maps.google.com/?q=Ternate+Tidore', 'Twin volcanic sultanate islands framed by clove slopes and Tolire Crater Lake.')
)
INSERT INTO public.destinations (
  province_id, slug, name, city_or_regency, region_label,
  base_price_usd, is_popular, popular_order, thumbnail_url, google_maps_url, description
)
SELECT
  p.id, ds.slug, ds.name, ds.city_or_regency, ds.region_label,
  ds.base_price_usd, ds.is_popular, ds.popular_order, ds.thumbnail_url, ds.google_maps_url, ds.description
FROM dest_seed ds
JOIN prov p ON p.slug = ds.prov_slug
ON CONFLICT (slug) DO UPDATE
SET
  thumbnail_url = COALESCE(NULLIF(TRIM(public.destinations.thumbnail_url), ''), EXCLUDED.thumbnail_url),
  google_maps_url = COALESCE(NULLIF(TRIM(public.destinations.google_maps_url), ''), EXCLUDED.google_maps_url),
  description = COALESCE(NULLIF(TRIM(public.destinations.description), ''), EXCLUDED.description);

-- ----------------------------------------------------------------------------
-- 5. KOLASE 3 FOTO ASIMETRIS UNTUK DESTINASI POPULER (destination_images)
-- ----------------------------------------------------------------------------
INSERT INTO public.destination_images (destination_id, image_url, layout_slot, caption)
SELECT d.id, img.url, img.slot, d.name
FROM public.destinations d
JOIN (VALUES
  ('borobudur-temple', 1, 'https://images.unsplash.com/photo-1596402184320-417e7178b2cd?auto=format&fit=crop&w=800&q=80'),
  ('borobudur-temple', 2, 'https://images.unsplash.com/photo-1555400038-63f5ba517a47?auto=format&fit=crop&w=800&q=80'),
  ('borobudur-temple', 3, 'https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=800&q=80'),
  ('king-ampat', 1, 'https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=800&q=80'),
  ('king-ampat', 2, 'https://images.unsplash.com/photo-1559128010-7c1ad6e1b6a5?auto=format&fit=crop&w=800&q=80'),
  ('king-ampat', 3, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=800&q=80'),
  ('toba-lake', 1, 'https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=800&q=80'),
  ('toba-lake', 2, 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=800&q=80'),
  ('toba-lake', 3, 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80'),
  ('mount-bromo', 1, 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=800&q=80'),
  ('mount-bromo', 2, 'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=800&q=80'),
  ('mount-bromo', 3, 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80'),
  ('jayawijaya-mountains', 1, 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80'),
  ('jayawijaya-mountains', 2, 'https://images.unsplash.com/photo-1454496522488-7a8e488e8606?auto=format&fit=crop&w=800&q=80'),
  ('jayawijaya-mountains', 3, 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80'),
  ('ubud', 1, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=800&q=80'),
  ('ubud', 2, 'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=800&q=80'),
  ('ubud', 3, 'https://images.unsplash.com/photo-1570789210967-2cac24afeb00?auto=format&fit=crop&w=800&q=80'),
  ('prambanan-temple', 1, 'https://images.unsplash.com/photo-1584810359583-96fc3448beaa?auto=format&fit=crop&w=800&q=80'),
  ('prambanan-temple', 2, 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=800&q=80'),
  ('prambanan-temple', 3, 'https://images.unsplash.com/photo-1596422846543-75c6fc197f07?auto=format&fit=crop&w=800&q=80')
) AS img(dest_slug, slot, url)
  ON d.slug = img.dest_slug
WHERE NOT EXISTS (
  SELECT 1 FROM public.destination_images di
  WHERE di.destination_id = d.id AND di.layout_slot = img.slot
);

-- ----------------------------------------------------------------------------
-- 6. PERBAIKI URL GAMBAR RUSAK (HTTP 404) JIKA SUDAH TERLANJUR TER-INSERT
-- ----------------------------------------------------------------------------
UPDATE public.provinces
SET banner_image_url = 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=1000&q=80'
WHERE slug = 'east-java'
  AND banner_image_url LIKE '%1589309736404-2e142a2acdf4%';

UPDATE public.destinations
SET thumbnail_url = CASE
  WHEN slug = 'ijen-crater' THEN 'https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=900&q=80'
  ELSE 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=900&q=80'
END
WHERE thumbnail_url LIKE '%1589309736404-2e142a2acdf4%';

UPDATE public.destination_images
SET image_url = 'https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=800&q=80'
WHERE image_url LIKE '%1589309736404-2e142a2acdf4%';

COMMIT;
