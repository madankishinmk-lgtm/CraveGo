package com.example.cravego.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cravego.util.PasswordUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        FoodEntity::class,
        CartEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CraveGoDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun foodDao(): FoodDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: CraveGoDatabase? = null

        fun getDatabase(context: Context): CraveGoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CraveGoDatabase::class.java,
                    "cravego_database"
                )
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {

            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }

            private fun seedDatabase(database: CraveGoDatabase) {
                // Seed default demo user
                val demoUser = UserEntity(
                    fullName = "Student User",
                    email = "student@cravego.com",
                    passwordHash = PasswordUtils.hashPassword("password123"),
                    phoneNumber = "081234567890",
                    preferredArea = "Main Campus Area"
                )
                database.userDao().insertUser(demoUser)

                // Seed food menu items
                val sampleFoods = listOf(
                    FoodEntity(
                        name = "Chicken Rice Bowl",
                        description = "Special aromatic rice served with savory grilled chicken, sambal, and fresh cucumber slices.",
                        price = 28000.0,
                        category = "Rice",
                        imageResName = "ic_food_chicken_rice",
                        isFeatured = true,
                        rating = 4.9
                    ),
                    FoodEntity(
                        name = "Beef Rendang Rice",
                        description = "Tender slow-cooked beef rendang in rich coconut curry spices served with warm steamed rice.",
                        price = 35000.0,
                        category = "Rice",
                        imageResName = "ic_food_rendang",
                        isFeatured = true,
                        rating = 5.0
                    ),
                    FoodEntity(
                        name = "Nasi Goreng Special",
                        description = "Classic Indonesian fried rice topped with fried egg, chicken satay, and crispy crackers.",
                        price = 25000.0,
                        category = "Rice",
                        imageResName = "ic_food_fried_rice",
                        isFeatured = false,
                        rating = 4.7
                    ),
                    FoodEntity(
                        name = "Ayam Geprek Sambal Bawang",
                        description = "Crispy fried chicken smashed with extra spicy garlic sambal and warm white rice.",
                        price = 24000.0,
                        category = "Chicken",
                        imageResName = "ic_food_geprek",
                        isFeatured = true,
                        rating = 4.8
                    ),
                    FoodEntity(
                        name = "Chicken Katsu Curry",
                        description = "Golden crispy chicken cutlet served with rich Japanese curry sauce over warm rice.",
                        price = 32000.0,
                        category = "Chicken",
                        imageResName = "ic_food_katsu",
                        isFeatured = false,
                        rating = 4.6
                    ),
                    FoodEntity(
                        name = "Chicken Teriyaki Bowl",
                        description = "Succulent grilled chicken glazed with sweet and savory teriyaki sauce over steamed rice.",
                        price = 30000.0,
                        category = "Chicken",
                        imageResName = "ic_food_teriyaki",
                        isFeatured = false,
                        rating = 4.7
                    ),
                    FoodEntity(
                        name = "Mie Goreng Special",
                        description = "Savory stir-fried egg noodles with vegetables, shredded chicken, and fried egg.",
                        price = 22000.0,
                        category = "Noodles",
                        imageResName = "ic_food_fried_noodles",
                        isFeatured = true,
                        rating = 4.8
                    ),
                    FoodEntity(
                        name = "Spicy Ramen Bowl",
                        description = "Rich spicy chicken broth ramen served with tender chashu, soft-boiled egg, and nori.",
                        price = 34000.0,
                        category = "Noodles",
                        imageResName = "ic_food_ramen",
                        isFeatured = false,
                        rating = 4.9
                    ),
                    FoodEntity(
                        name = "Mie Ayam Bakso",
                        description = "Traditional chicken noodles served with savory beef meatballs and warm chicken broth.",
                        price = 20000.0,
                        category = "Noodles",
                        imageResName = "ic_food_mie_ayam",
                        isFeatured = false,
                        rating = 4.6
                    ),
                    FoodEntity(
                        name = "Crispy French Fries",
                        description = "Golden crunchy potato fries seasoned with sea salt or savory cheese seasoning.",
                        price = 15000.0,
                        category = "Snacks",
                        imageResName = "ic_food_fries",
                        isFeatured = false,
                        rating = 4.5
                    ),
                    FoodEntity(
                        name = "Crispy Spring Rolls",
                        description = "Crispy fried vegetable and chicken spring rolls served with sweet chili dip.",
                        price = 16000.0,
                        category = "Snacks",
                        imageResName = "ic_food_spring_rolls",
                        isFeatured = false,
                        rating = 4.6
                    ),
                    FoodEntity(
                        name = "Chicken Nuggets Set",
                        description = "6 pieces of golden crunchy chicken nuggets served with BBQ and tartar sauce.",
                        price = 18000.0,
                        category = "Snacks",
                        imageResName = "ic_food_nuggets",
                        isFeatured = false,
                        rating = 4.5
                    ),
                    FoodEntity(
                        name = "Fresh Iced Milk Tea",
                        description = "Refreshing black tea blended with rich milk and chewy boba pearls.",
                        price = 15000.0,
                        category = "Drinks",
                        imageResName = "ic_drink_boba",
                        isFeatured = true,
                        rating = 4.9
                    ),
                    FoodEntity(
                        name = "Creamy Iced Coffee Latte",
                        description = "Premium espresso shot blended with fresh cold milk and sweet palm sugar.",
                        price = 18000.0,
                        category = "Drinks",
                        imageResName = "ic_drink_coffee",
                        isFeatured = true,
                        rating = 4.9
                    ),
                    FoodEntity(
                        name = "Fresh Orange Juice",
                        description = "Pure freshly squeezed orange juice served chilled for a natural vitamin burst.",
                        price = 12000.0,
                        category = "Drinks",
                        imageResName = "ic_drink_orange",
                        isFeatured = false,
                        rating = 4.7
                    ),
                    FoodEntity(
                        name = "Chocolate Lava Cake",
                        description = "Warm chocolate cake with a molten chocolate center served with vanilla ice cream.",
                        price = 25000.0,
                        category = "Desserts",
                        imageResName = "ic_dessert_cake",
                        isFeatured = true,
                        rating = 4.9
                    ),
                    FoodEntity(
                        name = "Vanilla Ice Cream Sundae",
                        description = "Two scoops of rich vanilla ice cream drizzled with chocolate sauce and sprinkles.",
                        price = 14000.0,
                        category = "Desserts",
                        imageResName = "ic_dessert_icecream",
                        isFeatured = false,
                        rating = 4.7
                    )
                )

                database.foodDao().insertFoods(sampleFoods)
            }
        }
    }
}
