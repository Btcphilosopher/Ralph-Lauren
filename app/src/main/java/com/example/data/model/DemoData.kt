package com.example.data.model

import java.util.Locale

object DemoData {

    val products: List<Product> by lazy {
        val list = mutableListOf<Product>()
        
        // 1. MEN PRODUCTS (35 products)
        val menBrands = listOf("Polo Ralph Lauren", "Ralph Lauren Purple Label", "Double RL")
        val menColors = listOf("Navy", "Cream", "White", "Subtle Burgundy", "Black", "Olive", "Heather Grey", "Khaki")
        val menSizes = listOf("XS", "S", "M", "L", "XL", "XXL")
        val menCategories = listOf("Polo Shirts", "Shirts", "Knitwear", "Jackets", "Coats", "Trousers", "Shoes", "Accessories")
        
        val menNames = mapOf(
            "Polo Shirts" to listOf("Classic Fit Mesh Polo", "Custom Slim Fit Interlock Polo", "Featherweight Mesh Polo Shirt", "The Earth Polo Shirt"),
            "Shirts" to listOf("Classic Fit Oxford Shirt", "Slim Fit Garment-Dyed Shirt", "Plaid Twill Workshirt", "Linen Utility Shirt"),
            "Knitwear" to listOf("Cable-Knit Cotton Sweater", "Washable Cashmere Crewneck", "Cricket V-Neck Sweater", "Pique-Knit Cotton Quarter-Zip"),
            "Jackets" to listOf("Water-Repellent Windbreaker", "Suede Cafe Racer Jacket", "Bi-Swing Windbreaker", "Denim Trucker Jacket"),
            "Coats" to listOf("Classic Trench Coat", "Down-Fill Puffer Coat", "Wool-Blend Car Coat", "Double-Breasted Overcoat"),
            "Trousers" to listOf("Stretch Straight Chino", "Slim Fit Stretch Trouser", "Military Utility Pant", "Corduroy Pleated Pant"),
            "Shoes" to listOf("Suede Penny Loafer", "Leather Heritage Sneaker", "Chelsea Suede Boot", "Hand-Burnished Calfskin Oxford"),
            "Accessories" to listOf("Leather Brass-Buckle Belt", "Polo Bear Cotton Twill Cap", "Silk Knit Club Tie", "Vachetta Leather Card Case")
        )

        // Generate 35 Men's items
        for (i in 1..35) {
            val category = menCategories[(i - 1) % menCategories.size]
            val categoryNames = menNames[category] ?: listOf("Classic Men's Article")
            val name = categoryNames[(i - 1) % categoryNames.size] + " " + (if (i > 8) "#${i}" else "")
            val brand = menBrands[(i - 1) % menBrands.size]
            val basePrice = 85.0 + (i * 12.0)
            val salePrice = if (i % 5 == 0) (basePrice * 0.75).toInt().toDouble() else null
            
            // Premium unsplash apparel images
            val imageSeed = 100 + i
            val imageUrls = listOf(
                "https://images.unsplash.com/photo-1598033129183-c4f50c736f10?auto=format&fit=crop&w=600&q=80", // black shirt
                "https://images.unsplash.com/photo-1617137968427-85924c800a22?auto=format&fit=crop&w=600&q=80", // formal jacket
                "https://images.unsplash.com/photo-1620012253295-c05518e99309?auto=format&fit=crop&w=600&q=80"  // white shirt
            )

            list.add(
                Product(
                    id = "M$i",
                    name = name.trim(),
                    brand = brand,
                    category = category,
                    gender = Gender.MEN,
                    description = "This elegant $brand garment is designed for the modern gentleman, combining our heritage tailoring with contemporary wearability. Featuring premium details and crafted with exceptional quality.",
                    price = basePrice,
                    salePrice = salePrice,
                    colors = menColors.shuffled().take(3),
                    sizes = menSizes,
                    material = if (category == "Knitwear") "100% Cashmere" else "100% Pima Cotton",
                    careInfo = "Dry clean or machine wash cold on a gentle cycle. Reshape and dry flat.",
                    imageUrls = imageUrls,
                    stock = generateStockMap(menColors, menSizes),
                    collection = if (i % 3 == 0) "Spring / Summer" else "Polo Classics"
                )
            )
        }

        // 2. WOMEN PRODUCTS (35 products)
        val womenBrands = listOf("Ralph Lauren Collection", "Lauren Ralph Lauren", "Polo Ralph Lauren")
        val womenColors = listOf("Cream", "White", "Navy", "Black", "Dusty Pink", "Camel", "Soft Sand", "Sage")
        val womenSizes = listOf("XS", "S", "M", "L", "XL")
        val womenCategories = listOf("Dresses", "Shirts", "Knitwear", "Jackets", "Coats", "Trousers", "Skirts", "Bags")

        val womenNames = mapOf(
            "Dresses" to listOf("Georgette A-Line Dress", "Floral Silk Midi Dress", "Pleated Crepe Shirtdress", "Linen Halter Dress"),
            "Shirts" to listOf("Classic Linen Shirt", "Silk Twill Blouse", "Striped Broadcloth Shirt", "Knit Cotton Henly Blouse"),
            "Knitwear" to listOf("Cable Wool-Cashmere Cardigan", "Ribbed Mockneck Sweater", "V-Neck Linen Pullover", "Silk Blend Crewneck"),
            "Jackets" to listOf("Double-Breasted Blazer", "Belted Linen Jacket", "Tweed Tailored Blazer", "Denim Jacket with Shearling"),
            "Coats" to listOf("Double-Face Cashmere Coat", "Water-Resistant Trench Coat", "Wool-Blend Wrap Coat", "Shearling Moto Coat"),
            "Trousers" to listOf("Wide-Leg Linen Trouser", "Stretch Ponte Skinny Pant", "Cropped Sailor Pant", "Wool Crepe Straight Pant"),
            "Skirts" to listOf("Pleated Georgette Skirt", "Floral Tiered Midi Skirt", "A-Line Denim Skirt", "Wrap Linen Skirt"),
            "Bags" to listOf("Vachetta Leather Tote", "Mini Saddle Crossbody Bag", "Crocodile-Embossed Clutch", "Polo ID Leather Shoulder Bag")
        )

        // Generate 35 Women's items
        for (i in 1..35) {
            val category = womenCategories[(i - 1) % womenCategories.size]
            val categoryNames = womenNames[category] ?: listOf("Classic Women's Article")
            val name = categoryNames[(i - 1) % categoryNames.size] + " " + (if (i > 8) "#${i}" else "")
            val brand = womenBrands[(i - 1) % womenBrands.size]
            val basePrice = 110.0 + (i * 15.0)
            val salePrice = if (i % 4 == 0) (basePrice * 0.8).toInt().toDouble() else null
            
            val imageUrls = listOf(
                "https://images.unsplash.com/photo-1549064482-6779ba329226?auto=format&fit=crop&w=600&q=80", // dress / elegant
                "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=600&q=80", // woman portrait
                "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=600&q=80"  // fashion pose
            )

            list.add(
                Product(
                    id = "W$i",
                    name = name.trim(),
                    brand = brand,
                    category = category,
                    gender = Gender.WOMEN,
                    description = "An exquisite $category piece reflecting the sophisticated elegance of $brand. Expertly crafted with ultra-soft fibers and cut to a timeless silhouette.",
                    price = basePrice,
                    salePrice = salePrice,
                    colors = womenColors.shuffled().take(3),
                    sizes = womenSizes,
                    material = if (category == "Knitwear" || category == "Coats") "70% Virgin Wool, 30% Cashmere" else "100% Linen",
                    careInfo = "Professional dry clean recommended.",
                    imageUrls = imageUrls,
                    stock = generateStockMap(womenColors, womenSizes),
                    collection = if (i % 3 == 0) "Spring / Summer" else "Collection Classics"
                )
            )
        }

        // 3. CHILDREN PRODUCTS (20 products)
        val childrenBrands = listOf("Polo Ralph Lauren Children", "Polo Ralph Lauren Baby")
        val childrenColors = listOf("White", "Navy Blue", "Bright Red", "Pale Pink", "Sky Blue", "Yellow")
        val childrenSizes = listOf("2T", "3T", "4T", "5", "6", "S (8)", "M (10-12)")
        val childrenCategories = listOf("Boys", "Girls", "Baby", "Clothing", "Shoes", "Accessories")

        val childNames = listOf(
            "Cotton Mesh Polo Shirt", "Polo Bear Cotton Sweater", "Cotton Chino Pant", "Striped Knit Dress",
            "Hooded Windbreaker", "Cable-Knit Cardigan", "Oxford Button-Down", "Pique Short-Sleeve Polo",
            "Terry Hooded Cover-Up", "Canvas Slip-On Sneaker", "Cotton Bucket Hat", "Baby Cable Blanket"
        )

        for (i in 1..20) {
            val category = childrenCategories[(i - 1) % childrenCategories.size]
            val name = childNames[(i - 1) % childNames.size] + " " + (if (i > 12) "#${i}" else "")
            val brand = childrenBrands[(i - 1) % childrenBrands.size]
            val basePrice = 35.0 + (i * 4.0)
            val salePrice = if (i % 6 == 0) (basePrice * 0.7).toInt().toDouble() else null
            
            val imageUrls = listOf(
                "https://images.unsplash.com/photo-1519457431-44ccd64a579b?auto=format&fit=crop&w=600&q=80", // cute boy/kids polo
                "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&w=600&q=80"  // kid fashion
            )

            list.add(
                Product(
                    id = "C$i",
                    name = name.trim(),
                    brand = brand,
                    category = category,
                    gender = Gender.CHILDREN,
                    description = "Our classic children's collection brings iconic Ralph Lauren style to the little ones. Durable, comfortable, and beautifully constructed for everyday adventures.",
                    price = basePrice,
                    salePrice = salePrice,
                    colors = childrenColors.shuffled().take(2),
                    sizes = childrenSizes,
                    material = "100% Ringspun Cotton",
                    careInfo = "Machine washable. Low tumble dry.",
                    imageUrls = imageUrls,
                    stock = generateStockMap(childrenColors, childrenSizes)
                )
            )
        }

        // 4. HOME PRODUCTS (10 products)
        val homeBrands = listOf("Ralph Lauren Home")
        val homeColors = listOf("Cream", "Ivory", "Saddle Brown", "Navy", "Silver")
        val homeSizes = listOf("Single", "Double", "King", "Super King", "Standard")
        val homeCategories = listOf("Furniture", "Bedding", "Bath", "Dining", "Decor")

        val homeNames = listOf(
            "Wyatt Leather Tray", "Spencer Sateen Pillowcase Set", "Palmer Bath Towel", "Anson Serving Bowl",
            "High-Thread-Count Sateen Duvet Cover", "Montgomery Crystal Decanter", "Oxford Stripe Bedding Set", "Vachetta Leather Desk Blotter"
        )

        for (i in 1..10) {
            val category = homeCategories[(i - 1) % homeCategories.size]
            val name = homeNames[(i - 1) % homeNames.size]
            val brand = homeBrands[0]
            val basePrice = 45.0 + (i * 25.0)
            val salePrice = if (i % 3 == 0) (basePrice * 0.85).toInt().toDouble() else null
            
            val imageUrls = listOf(
                "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=600&q=80", // elegant bed/decor
                "https://images.unsplash.com/photo-1583847268964-b28dc8f51f92?auto=format&fit=crop&w=600&q=80"  // elegant home
            )

            list.add(
                Product(
                    id = "H$i",
                    name = name,
                    brand = brand,
                    category = category,
                    gender = Gender.HOME,
                    description = "Bring the classic estate lifestyle into your private residence with the premium craftsmanship of $brand. Each piece is designed to be timeless.",
                    price = basePrice,
                    salePrice = salePrice,
                    colors = homeColors.shuffled().take(2),
                    sizes = homeSizes.shuffled().take(2),
                    material = "100% Egyptian Cotton / Full Grain Leather / Lead-Free Crystal",
                    careInfo = "Clean using brand-recommended upholstery cleaners or premium cycle wash.",
                    imageUrls = imageUrls,
                    stock = generateStockMap(homeColors, homeSizes)
                )
            )
        }

        // 5. FRAGRANCE & ACCESSORIES (5 products)
        val luxuryBrands = listOf("Ralph Lauren Fragrances", "Polo Ralph Lauren")
        val luxColors = listOf("Transparent Blue", "Amber Gold", "Chrome Silver", "Classic Black", "Vachetta Tan")
        val luxSizes = listOf("75ml", "125ml", "One Size")
        val luxCategories = listOf("Fragrance", "Accessories")

        val luxNames = listOf(
            "Polo Blue Eau de Parfum", "Ralph's Club Eau de Parfum", "Polo Red Intense Cologne", "Vachetta Leather Billfold Wallet", "Leather Luggage Tag Set"
        )

        for (i in 1..5) {
            val isFragrance = i <= 3
            val category = if (isFragrance) "Fragrance" else "Accessories"
            val name = luxNames[i - 1]
            val brand = if (isFragrance) luxuryBrands[0] else luxuryBrands[1]
            val basePrice = if (isFragrance) 78.0 else 145.0
            val salePrice = if (i == 3) 55.0 else null
            
            val imageUrls = listOf(
                "https://images.unsplash.com/photo-1594035910387-fea47794261f?auto=format&fit=crop&w=600&q=80", // premium cologne bottle
                "https://images.unsplash.com/photo-1592945403244-b3fbafd7f539?auto=format&fit=crop&w=600&q=80"  // leather wallet / purse
            )

            list.add(
                Product(
                    id = "A$i",
                    name = name,
                    brand = brand,
                    category = category,
                    gender = if (category == "Fragrance") Gender.FRAGRANCE else Gender.ACCESSORIES,
                    description = "An exquisite luxury essential from Ralph Lauren. Designed for maximum sensory delight and long-lasting durability.",
                    price = basePrice,
                    salePrice = salePrice,
                    colors = listOf(luxColors[i - 1]),
                    sizes = if (isFragrance) listOf("75ml", "125ml") else listOf("One Size"),
                    material = if (isFragrance) "Eau de Parfum Concentrate" else "Handmade Full-Grain Cowhide",
                    careInfo = if (isFragrance) "Store in a cool dry place, out of direct sunlight." else "Avoid contact with water and moisturize occasionally with premium leather balm.",
                    imageUrls = imageUrls,
                    stock = generateStockMap(luxColors, luxSizes)
                )
            )
        }
        
        list
    }

    private fun generateStockMap(colors: List<String>, sizes: List<String>): Map<String, StockStatus> {
        val map = mutableMapOf<String, StockStatus>()
        var counter = 0
        for (color in colors) {
            for (size in sizes) {
                // Generate varied stock levels
                val status = when (counter % 12) {
                    0 -> StockStatus.OUT_OF_STOCK
                    1, 2 -> StockStatus.LOW_STOCK
                    else -> StockStatus.IN_STOCK
                }
                map["$color-$size"] = status
                counter++
            }
        }
        return map
    }

    val stores: List<Store> = listOf(
        Store(
            id = "S1",
            name = "Ralph Lauren New Bond Street",
            address = "1 New Bond St, Mayfair",
            city = "London",
            postcode = "W1S 3RL",
            phone = "+44 20 7535 4600",
            hours = listOf("Mon - Sat: 10:00 AM - 7:00 PM", "Sun: 12:00 PM - 6:00 PM"),
            distance = 1.2,
            services = listOf("Private Styling", "Custom Tailoring", "Made-to-Measure", "In-Store Pickup")
        ),
        Store(
            id = "S2",
            name = "Polo Ralph Lauren Regent Street",
            address = "169-173 Regent St",
            city = "London",
            postcode = "W1B 4HZ",
            phone = "+44 20 7113 7400",
            hours = listOf("Mon - Sat: 10:00 AM - 8:00 PM", "Sun: 12:00 PM - 6:00 PM"),
            distance = 0.8,
            services = listOf("Custom Embroidery", "Polo Bear Customizer", "Childrenswear Hub", "Gift Wrapping")
        ),
        Store(
            id = "S3",
            name = "Ralph Lauren Chelsea Manor",
            address = "85 King's Rd, Chelsea",
            city = "London",
            postcode = "SW3 4NX",
            phone = "+44 20 7591 2200",
            hours = listOf("Mon - Sat: 10:00 AM - 6:30 PM", "Sun: 11:30 AM - 5:30 PM"),
            distance = 2.4,
            services = listOf("Home Design Consultation", "Personal Styling", "Vip Dressing Suites")
        )
    )

    val journalArticles: List<JournalArticle> = listOf(
        JournalArticle(
            id = "J1",
            title = "THE SPRING ESTATE",
            description = "Introducing our latest Spring/Summer curation, shot in the timeless coastal estates of Connecticut.",
            imageUrl = "https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=800&q=80",
            content = "This season, the Ralph Lauren design aesthetic draws deep inspiration from coastal living, combining heritage tailoring with effortless breezy linen constructs. Classic navy blazers and crisp oxford cottons are juxtaposed with cable knit crewnecks designed for cooler evenings. Explore the complete timeless wardrobe built to endure and elevate every occasion.",
            relatedProductIds = listOf("M1", "M5", "W1", "W9")
        ),
        JournalArticle(
            id = "J2",
            title = "A LEGENDARY HERITAGE",
            description = "The rich historical journey of the iconic Oxford Shirt, from a sporting staple to a global style cornerstone.",
            imageUrl = "https://images.unsplash.com/photo-1479064555552-3ef4979f8908?auto=format&fit=crop&w=800&q=80",
            content = "Initially introduced as a sporting knit in the early 1900s, the Ralph Lauren Oxford Button-Down has become the absolute defining symbol of American preppy chic. Our meticulously balanced collar roll, signature box pleat, and masterfully embroidered pony logo require hours of careful precision to create. It is a wardrobe item that tells a story of authentic design.",
            relatedProductIds = listOf("M2", "W2", "C1")
        ),
        JournalArticle(
            id = "J3",
            title = "THE GOLDEN HOUR STYLE",
            description = "A visual diary featuring the Double RL collection of refined leather items and utility denim wear.",
            imageUrl = "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=800&q=80",
            content = "Inspired by the rugged character of the American West, the Double RL collection pays strict homage to vintage workwear. We use raw selvedge denim woven on traditional loom machines, vegetable-tanned hardware leather that gains rich character with years of use, and rugged brass embellishments that speak to genuine vintage craftsmanship.",
            relatedProductIds = listOf("M3", "M11", "A4")
        )
    )
}
