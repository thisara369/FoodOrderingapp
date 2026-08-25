package com.example.e_commercefoodordering.data.local

import com.example.e_commercefoodordering.R
import com.example.e_commercefoodordering.domain.model.Category
import com.example.e_commercefoodordering.domain.model.FoodItem
import com.example.e_commercefoodordering.domain.model.Order
import com.example.e_commercefoodordering.domain.model.PaymentMethod
import com.example.e_commercefoodordering.domain.model.PromoCode
import com.example.e_commercefoodordering.domain.model.User

object MockDataSource {
    val initialUser = User(
        id = "usr_001",
        name = "Alex Johnson",
        email = "user@example.com",
        phone = "+1 (555) 234-5678",
        address = "742 Evergreen Terrace, Springfield, OR 97477",
        avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
        imageRes = R.drawable.user_avatar
    )

    val categories = listOf(
        Category(id = "all", name = "All", iconName = "restaurant"),
        Category(id = "burgers", name = "Burgers", iconName = "lunch_dining"),
        Category(id = "pizza", name = "Pizza", iconName = "local_pizza"),
        Category(id = "asian", name = "Asian & Bowls", iconName = "ramen_dining"),
        Category(id = "desserts", name = "Desserts", iconName = "cake"),
        Category(id = "beverages", name = "Beverages", iconName = "local_cafe")
    )

    val foodItems = listOf(
        FoodItem(
            id = "f1",
            name = "Classic Double Smash Burger",
            categoryId = "burgers",
            price = 11.99,
            originalPrice = 14.99,
            rating = 4.8,
            reviewCount = 320,
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_burger,
            description = "Two juicy smashed Angus beef patties with melted cheddar cheese, crisp iceberg lettuce, caramelized onions, pickles, and our signature secret house burger sauce on a toasted brioche bun.",
            calories = 780,
            prepTimeMinutes = 15,
            isPopular = true
        ),
        FoodItem(
            id = "f2",
            name = "Crispy Truffle Bacon Burger",
            categoryId = "burgers",
            price = 13.50,
            originalPrice = 15.00,
            rating = 4.9,
            reviewCount = 210,
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_burger,
            description = "Premium beef patty, smoked applewood bacon, melted Swiss cheese, crispy fried onion strings, and black truffle garlic aioli on a butter-brushed potato roll.",
            calories = 890,
            prepTimeMinutes = 18,
            isPopular = true
        ),
        FoodItem(
            id = "f3",
            name = "Spicy Jalapeno Crunch Burger",
            categoryId = "burgers",
            price = 10.99,
            rating = 4.6,
            reviewCount = 145,
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_burger,
            description = "Grilled beef patty topped with pepper jack cheese, pickled jalapeños, crispy tortilla strips, and chipotle mayo.",
            calories = 720,
            prepTimeMinutes = 14,
            isPopular = false
        ),
        FoodItem(
            id = "f4",
            name = "Artisan Pepperoni & Hot Honey Pizza",
            categoryId = "pizza",
            price = 16.99,
            originalPrice = 19.99,
            rating = 4.9,
            reviewCount = 450,
            imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_pizza,
            description = "Wood-fired sourdough crust layered with San Marzano tomato sauce, fresh buffalo mozzarella, crispy cupping pepperoni, and a generous drizzle of chili-infused hot honey.",
            calories = 1100,
            prepTimeMinutes = 22,
            isPopular = true
        ),
        FoodItem(
            id = "f5",
            name = "Four Cheese Margherita Rustica",
            categoryId = "pizza",
            price = 14.50,
            rating = 4.7,
            reviewCount = 280,
            imageUrl = "https://images.unsplash.com/photo-1604382354936-07c5d9983bd3?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_pizza,
            description = "Classic Neapolitan pizza with Italian tomatoes, mozzarella di bufala, gorgonzola, parmesan shavings, and aromatic fresh sweet basil leaves.",
            calories = 950,
            prepTimeMinutes = 20,
            isPopular = false
        ),
        FoodItem(
            id = "f6",
            name = "Truffle Mushroom & Prosciutto Pizza",
            categoryId = "pizza",
            price = 18.00,
            rating = 4.8,
            reviewCount = 190,
            imageUrl = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_pizza,
            description = "Creamy garlic white base, sautéed wild porcini mushrooms, aged fontina cheese, fresh arugula, and delicate slices of Parma prosciutto.",
            calories = 1020,
            prepTimeMinutes = 25,
            isPopular = true
        ),
        FoodItem(
            id = "f7",
            name = "Tokyo Tonkotsu Ramen",
            categoryId = "asian",
            price = 15.25,
            originalPrice = 17.50,
            rating = 4.9,
            reviewCount = 510,
            imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_ramen,
            description = "Rich 16-hour pork bone broth served with springy handmade ramen noodles, slow-braised chashu pork belly, ajitsuke tamago soft-boiled egg, nori, bamboo shoots, and scallions.",
            calories = 820,
            prepTimeMinutes = 15,
            isPopular = true
        ),
        FoodItem(
            id = "f8",
            name = "Teriyaki Salmon Rice Bowl",
            categoryId = "asian",
            price = 16.50,
            rating = 4.8,
            reviewCount = 220,
            imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_salmon_bowl,
            description = "Pan-seared Atlantic salmon glazed with sweet teriyaki sauce over steamed jasmine rice, accompanied by edamame, sliced avocado, pickled ginger, and sesame seeds.",
            calories = 640,
            prepTimeMinutes = 16,
            isPopular = false
        ),
        FoodItem(
            id = "f9",
            name = "Molten Lava Chocolate Cake",
            categoryId = "desserts",
            price = 7.99,
            originalPrice = 9.50,
            rating = 4.9,
            reviewCount = 380,
            imageUrl = "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_cake,
            description = "Warm Belgian dark chocolate cake with an oozy liquid chocolate center, dusted with powdered sugar and served with fresh raspberries.",
            calories = 520,
            prepTimeMinutes = 10,
            isPopular = true
        ),
        FoodItem(
            id = "f10",
            name = "New York Strawberry Cheesecake",
            categoryId = "desserts",
            price = 6.99,
            rating = 4.7,
            reviewCount = 195,
            imageUrl = "https://images.unsplash.com/photo-1533134242443-d4fd215305ad?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_cake,
            description = "Silky smooth Philadelphia cream cheesecake on a buttery graham cracker crust, topped with homemade strawberry compote.",
            calories = 460,
            prepTimeMinutes = 8,
            isPopular = false
        ),
        FoodItem(
            id = "f11",
            name = "Iced Caramel Macchiato",
            categoryId = "beverages",
            price = 4.99,
            rating = 4.8,
            reviewCount = 410,
            imageUrl = "https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_coffee,
            description = "Freshly pulled espresso shots layered with vanilla syrup, chilled whole milk, and finished with buttery caramel drizzle over ice.",
            calories = 240,
            prepTimeMinutes = 5,
            isPopular = true
        ),
        FoodItem(
            id = "f12",
            name = "Fresh Mango Passionfruit Cooler",
            categoryId = "beverages",
            price = 5.25,
            rating = 4.7,
            reviewCount = 160,
            imageUrl = "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?auto=format&fit=crop&w=800&q=80",
            imageRes = R.drawable.food_coffee,
            description = "Crushed ripe Alphonso mangoes, tangy passionfruit puree, sparkling mineral water, fresh mint leaves, and a slice of lime.",
            calories = 150,
            prepTimeMinutes = 5,
            isPopular = false
        )
    )

    val promoCodes = listOf(
        PromoCode("DISCOUNT10", 10.0, 15.0, "10% off on orders above $15"),
        PromoCode("FEAST20", 20.0, 30.0, "20% off on orders above $30"),
        PromoCode("SAVE5", 5.0, 10.0, "5% instant savings on any order")
    )

    val pastOrders = listOf(
        Order(
            id = "ORD-89211",
            items = emptyList(),
            subtotal = 32.24,
            deliveryFee = 0.0,
            tax = 2.58,
            discount = 3.22,
            total = 31.60,
            deliveryAddress = "742 Evergreen Terrace, Springfield, OR",
            paymentMethod = PaymentMethod.CREDIT_CARD,
            timestamp = System.currentTimeMillis() - 86400000 * 2,
            status = "Delivered"
        ),
        Order(
            id = "ORD-76342",
            items = emptyList(),
            subtotal = 16.99,
            deliveryFee = 2.99,
            tax = 1.36,
            discount = 0.0,
            total = 21.34,
            deliveryAddress = "742 Evergreen Terrace, Springfield, OR",
            paymentMethod = PaymentMethod.APPLE_GOOGLE_PAY,
            timestamp = System.currentTimeMillis() - 86400000 * 6,
            status = "Delivered"
        )
    )
}
