package com.example.lacafeteriaa.database

import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.database.CursorWindow
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.lacafeteriaa.CartItem
import com.example.lacafeteriaa.Category
import com.example.lacafeteriaa.FavCartItem
import java.lang.reflect.Field

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)

    companion object {
        private const val DATABASE_NAME = "UserDatabase.db"
        private const val DATABASE_VERSION = 17 // 🚀 INCREASE THIS VERSION TO FORCE UPDATE
        private var instance: DatabaseHelper? = null

        @Synchronized
        fun getInstance(context: Context): DatabaseHelper {
            if (instance == null) {
                instance = DatabaseHelper(context.applicationContext)
            }
            return instance!!
        }

        // Table Names
        private const val TABLE_USERS = "users"
        private const val TABLE_BOOKINGS = "bookings"
        private const val TABLE_CATEGORIES = "categories"
        private const val TABLE_SUBCATEGORY = "subcategories"
        private const val TABLE_FEEDBACK = "feedback"
        private const val TABLE_CART = "cart"
        private const val TABLE_FAVORITES = "favorites"
        private const val TABLE_TOPPINGS = "Toppings"
        private const val TABLE_ORDERS = "Orders"
        private const val TABLE_BILLS = "Bill"

        // Booking columns
        private const val COL_BOOKING_ID = "id"
        private const val COL_TABLE_NUMBER = "table_number"
        private const val COL_USER_EMAIL_FK = "user_email"
        private const val COL_DATE = "date"
        private const val COL_TIME = "time"


    // User table columns
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_USERNAME = "username"
        private const val COLUMN_PHONE = "phone"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_ROLE = "role"
        private const val COLUMN_PROFILE_IMAGE = "profile_image"

        // Categories table columns
        private const val COLUMN_CATEGORY_ID = "id"
        private const val COLUMN_CATEGORY_NAME = "categoryName"
        private const val COLUMN_CATEGORY_IMAGE = "categoryImage"

        // Subcategory Columns
        private const val COLUMN_SUBCATEGORY_ID = "id"
        private const val COLUMN_SUBCATEGORY_NAME = "name"
        private const val COLUMN_SUBCATEGORY_IMAGE = "image"
        private const val COLUMN_CATEGORY_ID_FK = "category_id"
        private const val COLUMN_SUBCATEGORY_PRICE = "price"
        private const val COLUMN_SUBCATEGORY_DESCRIPTION = "description"

        // Feedback table columns
        private const val COLUMN_FEEDBACK_ID = "id"
        private const val COLUMN_FEEDBACK_EMOJI = "emoji"
        private const val COLUMN_FEEDBACK_COMMENT = "comment"

        // Cart Table Columns
        private const val COLUMN_CART_ID = "id"
        private const val COLUMN_CART_NAME = "name"
        private const val COLUMN_CART_PRICE = "price"
        private const val COLUMN_CART_QUANTITY = "quantity"
        private const val COLUMN_CART_TOPPINGS = "toppings"

        // Favorites Table Columns
        private const val COLUMN_FAVORITE_ID = "id"
        private const val COLUMN_FAVORITE_NAME = "name"
        private const val COLUMN_FAVORITE_PRICE = "price"
        private const val COLUMN_FAVORITE_DESCRIPTION = "description"
        private const val COLUMN_FAVORITE_IMAGE = "image"

        //Toppings Table Column
        private const val COLUMN_TOPPING_ID = "topping_id"
        private const val COLUMN_TOPPING_NAME = "topping_name"
        private const val COLUMN_TOPPING_PRICE = "topping_price"
        private const val COLUMN_SUBCATEGORY_ID_FK = "subcategory_id_fk"

        // Order Table Columns
        private const val COLUMN_ORDER_ID = "id"
        private const val COLUMN_USER_NAME = "user_name"
        private const val COLUMN_USER_EMAIL = "user_email"
        private const val COLUMN_ITEMS = "items"
        private const val COLUMN_TOTAL_PRICE = "total_price"
        private const val COLUMN_ORDER_DATE = "order_date"

        //Bill
        private const val COLUMN_ADMIN_CUSTOMER_ID = "id"
        private const val COLUMN_ADMIN_CUSTOMER_NAME = "customer_name"
        private const val COLUMN_ADMIN_CUSTOMER_EMAIL = "customer_email"
        private const val COLUMN_ADMIN_CUSTOMER_ITEMS = "items"
        private const val COLUMN_ADMIN_CUSTOMER_TOTAL_PRICE = "total_price"
        private const val COLUMN_ADMIN_CUSTOMER_DATE = "date"



        // Shared Preferences Keys
        private const val LOGIN_STATUS = "login_status"
        private const val LOGGED_IN_USER_EMAIL = "logged_in_user_email"
        private const val FIRST_VISIT_KEY = "first_visit"
    }

    init {
        try {
            val field: Field = CursorWindow::class.java.getDeclaredField("sCursorWindowSize")
            field.isAccessible = true
            field.set(null, 100 * 1024 * 1024) // 100MB Cursor Window
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUserTableQuery = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT,
                $COLUMN_USERNAME TEXT,
                $COLUMN_PHONE TEXT,
                $COLUMN_EMAIL TEXT UNIQUE,
                $COLUMN_PASSWORD TEXT,
                $COLUMN_ROLE TEXT,
                $COLUMN_PROFILE_IMAGE BLOB 
            );
        """.trimIndent()


        // ✅ Then create bookings table
        val createBookingsTableQuery = """
            CREATE TABLE $TABLE_BOOKINGS (
                $COL_BOOKING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TABLE_NUMBER INTEGER NOT NULL,
                $COL_USER_EMAIL_FK TEXT NOT NULL,
                $COL_DATE TEXT NOT NULL,
                $COL_TIME TEXT NOT NULL,
                FOREIGN KEY($COL_USER_EMAIL_FK) REFERENCES $TABLE_USERS($COLUMN_EMAIL)
            );
        """.trimIndent()

        val createCategoriesTableQuery = """
            CREATE TABLE $TABLE_CATEGORIES (
                $COLUMN_CATEGORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CATEGORY_NAME TEXT UNIQUE,
                $COLUMN_CATEGORY_IMAGE TEXT
            );
        """.trimIndent()

        val createSubcategoryTableQuery = """
            CREATE TABLE $TABLE_SUBCATEGORY (
                $COLUMN_SUBCATEGORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_SUBCATEGORY_NAME TEXT NOT NULL,
                $COLUMN_SUBCATEGORY_PRICE REAL,
                $COLUMN_CATEGORY_ID_FK INTEGER,
                $COLUMN_SUBCATEGORY_DESCRIPTION TEXT,
                $COLUMN_SUBCATEGORY_IMAGE BLOB,
                FOREIGN KEY ($COLUMN_CATEGORY_ID_FK) REFERENCES $TABLE_CATEGORIES($COLUMN_CATEGORY_ID)
            );
        """.trimIndent()

        val createFeedbackTableQuery = """
            CREATE TABLE $TABLE_FEEDBACK (
                $COLUMN_FEEDBACK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FEEDBACK_EMOJI TEXT NOT NULL,
                $COLUMN_FEEDBACK_COMMENT TEXT NOT NULL
            );
            """.trimIndent()


        val createCartTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_CART (
                $COLUMN_CART_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CART_NAME TEXT NOT NULL,
                $COLUMN_CART_PRICE REAL NOT NULL,
                $COLUMN_CART_QUANTITY INTEGER NOT NULL DEFAULT 1,
                $COLUMN_CART_TOPPINGS TEXT
            );
        """.trimIndent()


        // ✅ Create favorites table
        val createFavoritesTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_FAVORITES (
                $COLUMN_FAVORITE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FAVORITE_NAME TEXT NOT NULL,
                $COLUMN_FAVORITE_PRICE REAL NOT NULL,
                $COLUMN_FAVORITE_DESCRIPTION TEXT,
                $COLUMN_FAVORITE_IMAGE BLOB
            );
        """.trimIndent()

        val createToppingsTableQuery = """
        CREATE TABLE $TABLE_TOPPINGS (
            $COLUMN_TOPPING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_TOPPING_NAME TEXT NOT NULL,
            $COLUMN_TOPPING_PRICE REAL NOT NULL,
            $COLUMN_SUBCATEGORY_ID_FK INTEGER NOT NULL,
            FOREIGN KEY ($COLUMN_SUBCATEGORY_ID_FK) REFERENCES $TABLE_SUBCATEGORY($COLUMN_SUBCATEGORY_ID)
            );
        """.trimIndent()

        val createOrdersTable = """
            CREATE TABLE $TABLE_ORDERS (
                $COLUMN_ORDER_ID INTEGER PRIMARY KEY AUTOINCREMENT, 
                $COLUMN_USER_NAME TEXT, 
                $COLUMN_USER_EMAIL TEXT, 
                $COLUMN_ITEMS TEXT, 
                $COLUMN_TOTAL_PRICE REAL,
                $COLUMN_ORDER_DATE TEXT
            );
        """.trimIndent()

        val createTableQuery = """
            CREATE TABLE $TABLE_BILLS (
                $COLUMN_ADMIN_CUSTOMER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ADMIN_CUSTOMER_NAME TEXT NOT NULL,
                $COLUMN_ADMIN_CUSTOMER_EMAIL TEXT NOT NULL,
                $COLUMN_ADMIN_CUSTOMER_ITEMS TEXT NOT NULL,
                $COLUMN_ADMIN_CUSTOMER_TOTAL_PRICE REAL NOT NULL,
                $COLUMN_ADMIN_CUSTOMER_DATE TEXT NOT NULL
            )
        """.trimIndent()


        db.execSQL(createUserTableQuery)
        db.execSQL(createBookingsTableQuery)
        db.execSQL(createCategoriesTableQuery)
        db.execSQL(createSubcategoryTableQuery)
        db.execSQL(createFeedbackTableQuery)
        db.execSQL(createCartTable)
        db.execSQL(createFavoritesTable)
        db.execSQL(createToppingsTableQuery)
        db.execSQL(createOrdersTable)
        db.execSQL(createTableQuery)


        Log.d("DatabaseHelper", "Favorites table created successfully 🚀")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 8) { // Change 8 to the latest version
            db.execSQL("""
            CREATE TABLE IF NOT EXISTS $TABLE_FEEDBACK (
                $COLUMN_FEEDBACK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FEEDBACK_EMOJI TEXT NOT NULL,
                $COLUMN_FEEDBACK_COMMENT TEXT NOT NULL
            );
        """.trimIndent())
        }
    }

    // Function to insert a new bill
    fun insertBill(customerName: String, customerEmail: String, items: String, totalPrice: Double, date: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ADMIN_CUSTOMER_NAME, customerName)
            put(COLUMN_ADMIN_CUSTOMER_EMAIL, customerEmail)
            put(COLUMN_ADMIN_CUSTOMER_ITEMS, items)
            put(COLUMN_ADMIN_CUSTOMER_TOTAL_PRICE, totalPrice)
            put(COLUMN_ADMIN_CUSTOMER_DATE, date)
        }
        return db.insert(TABLE_BILLS, null, values).also { db.close() }
    }

    // Function to retrieve all bills
    fun getAllBills(): List<Bill> {
        val billList = mutableListOf<Bill>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_BILLS ORDER BY $COLUMN_ADMIN_CUSTOMER_ID DESC", null)

        while (cursor.moveToNext()) {
            val bill = Bill(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ADMIN_CUSTOMER_ID)),
                customerName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADMIN_CUSTOMER_NAME)),
                customerEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADMIN_CUSTOMER_EMAIL)),
                items = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADMIN_CUSTOMER_ITEMS)),
                totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ADMIN_CUSTOMER_TOTAL_PRICE)),
                date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADMIN_CUSTOMER_DATE))
            )
            billList.add(bill)
        }
        cursor.close()
        db.close()
        return billList
    }

    // Function to delete a specific bill by ID
    fun deleteBill(billId: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_BILLS, "$COLUMN_ADMIN_CUSTOMER_ID = ?", arrayOf(billId.toString())).also { db.close() }
    }

    // Function to delete all bills
    fun clearAllBills() {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_BILLS")
        db.close()
    }

    // Login Status Management
    fun setLoginStatus(status: Boolean, email: String? = null) {
        sharedPreferences.edit().apply {
            putBoolean(LOGIN_STATUS, status)
            if (email != null) putString(LOGGED_IN_USER_EMAIL, email)
            apply()
        }
    }

    fun getLoginStatus(): Boolean = sharedPreferences.getBoolean(LOGIN_STATUS, false)

    fun getLoggedInUser(): String? = sharedPreferences.getString(LOGGED_IN_USER_EMAIL, null)

    fun logoutUser() {
        sharedPreferences.edit().apply {
            putBoolean(LOGIN_STATUS, false)
            remove(LOGGED_IN_USER_EMAIL)
            apply()
        }
    }

    fun isFirstVisit(): Boolean = sharedPreferences.getBoolean(FIRST_VISIT_KEY, true)

    fun setFirstVisitComplete() {
        sharedPreferences.edit().putBoolean(FIRST_VISIT_KEY, false).apply()
    }

    // User Registration
    fun registerUser(name: String, username: String, phone: String, email: String, password: String, role: String): Boolean {
        if (isEmailRegistered(email)) return false

        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_USERNAME, username)
            put(COLUMN_PHONE, phone)
            put(COLUMN_EMAIL, email)
            put(COLUMN_PASSWORD, password)
            put(COLUMN_ROLE, role)
        }

        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result != -1L
    }

    fun isEmailRegistered(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT 1 FROM $TABLE_USERS WHERE $COLUMN_EMAIL = ?", arrayOf(email))
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }

    fun authenticateUser(email: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT 1 FROM $TABLE_USERS WHERE $COLUMN_EMAIL = ? AND $COLUMN_PASSWORD = ?", arrayOf(email, password))
        val isValidUser = cursor.moveToFirst()
        cursor.close()
        db.close()
        return isValidUser
    }

    /// Get profile image from database (returns ByteArray)
    fun getProfileImage(email: String): ByteArray? {
        val db = readableDatabase
        val query = "SELECT $COLUMN_PROFILE_IMAGE FROM $TABLE_USERS WHERE $COLUMN_EMAIL = ?"
        val cursor = db.rawQuery(query, arrayOf(email))

        var imageByteArray: ByteArray? = null
        if (cursor.moveToFirst()) {
            val imageColumnIndex = cursor.getColumnIndex(COLUMN_PROFILE_IMAGE)
            if (imageColumnIndex >= 0) {
                imageByteArray = cursor.getBlob(imageColumnIndex)
            }
        }

        cursor.close()
        db.close()
        return imageByteArray
    }

    // Fetch user profile information
    fun getUserProfile(email: String): User? {
        val db = readableDatabase
        val query = """
        SELECT $COLUMN_NAME, $COLUMN_USERNAME, $COLUMN_PHONE, $COLUMN_EMAIL 
        FROM $TABLE_USERS 
        WHERE $COLUMN_EMAIL = ?
    """
        val cursor = db.rawQuery(query, arrayOf(email))

        var user: User? = null
        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
            val userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))
            user = User(name, username, phone, userEmail)
        }

        cursor.close()
        db.close()
        return user
    }

    fun getUserDetails(email: String): User? {
        val db = readableDatabase
        val query = """
        SELECT $COLUMN_NAME, $COLUMN_USERNAME, $COLUMN_PHONE, $COLUMN_EMAIL 
        FROM $TABLE_USERS 
        WHERE $COLUMN_EMAIL = ?
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(email))
        var user: User? = null

        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
            val userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))

            user = User(name, username, phone, userEmail)
        }

        cursor.close()
        db.close()
        return user
    }



    // Category Handling
    fun registerCategory(name: String, imagePath: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORY_NAME, name)
            put(COLUMN_CATEGORY_IMAGE, imagePath)
        }
        val result = db.insertWithOnConflict(TABLE_CATEGORIES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        db.close()
        return result != -1L
    }

    fun insertSubcategory(categoryId: Int, name: String, price: Double, description: String, imageUri: ByteArray?): Boolean {
        val db = writableDatabase
        return try {
            val values = ContentValues().apply {
                put(COLUMN_CATEGORY_ID_FK, categoryId)
                put(COLUMN_SUBCATEGORY_NAME, name)
                put(COLUMN_SUBCATEGORY_PRICE, price)
                put(COLUMN_SUBCATEGORY_DESCRIPTION, description)
                if (imageUri != null) {
                    put(COLUMN_SUBCATEGORY_IMAGE, imageUri)
                }

            }
            db.insert(TABLE_SUBCATEGORY, null, values) != -1L
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error inserting subcategory: ${e.message}")
            false
        } finally {
            db.close()
        }
    }

    // Fetch Subcategories
    fun getSubcategoriesByCategory(categoryId: Int): List<Subcategory> {
        val subcategoryList = mutableListOf<Subcategory>()
        val db = readableDatabase
        val cursor: Cursor? = db.rawQuery("SELECT * FROM $TABLE_SUBCATEGORY WHERE $COLUMN_CATEGORY_ID_FK = ?", arrayOf(categoryId.toString()))
        try {
            while (cursor?.moveToNext() == true) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_PRICE))
                val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_DESCRIPTION))
                val image = cursor.getBlob(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_IMAGE)) // Fix

                subcategoryList.add(Subcategory(id, name, categoryId, price, description, image))
            }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error fetching subcategories: ${e.message}")
        } finally {
            cursor?.close()
            db.close()
        }
        return subcategoryList
    }


    fun updateSubcategory(
        oldName: String,
        newName: String,
        categoryId: Int,
        price: Double,
        description: String,
        imageUri: ByteArray?
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_SUBCATEGORY_NAME, newName)
            put(COLUMN_SUBCATEGORY_PRICE, price)
            put(COLUMN_SUBCATEGORY_DESCRIPTION, description)
            if (imageUri != null) {
                put(COLUMN_SUBCATEGORY_IMAGE, imageUri)
            }
        }

        val rowsAffected = db.update(
            TABLE_SUBCATEGORY,
            values,
            "$COLUMN_SUBCATEGORY_NAME = ? AND $COLUMN_CATEGORY_ID_FK = ?",
            arrayOf(oldName, categoryId.toString())
        )

        db.close()
        return rowsAffected > 0
    }

    fun deleteSubcategory(subcategoryName: String, categoryId: Int): Boolean {
        val db = writableDatabase
        return try {
            val rowsDeleted = db.delete(
                TABLE_SUBCATEGORY,
                "$COLUMN_SUBCATEGORY_NAME = ? AND $COLUMN_CATEGORY_ID_FK = ?",
                arrayOf(subcategoryName, categoryId.toString())
            )
            rowsDeleted > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error deleting subcategory: ${e.message}")
            false
        } finally {
            db.close()
        }
    }

    fun isCategoryExists(categoryName: String): Boolean {
        val db = readableDatabase
        val query = "SELECT * FROM $TABLE_CATEGORIES WHERE $COLUMN_CATEGORY_NAME = ?"
        val cursor: Cursor = db.rawQuery(query, arrayOf(categoryName))
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }

    fun updateCategory(oldCategoryName: String, newCategoryName: String, imageBase64: String?): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORY_NAME, newCategoryName)
            if (imageBase64 != null) {
                put(COLUMN_CATEGORY_IMAGE, imageBase64)
            }
        }

        val rowsAffected = db.update(
            TABLE_CATEGORIES,
            values,
            "$COLUMN_CATEGORY_NAME = ?",
            arrayOf(oldCategoryName)
        )

        db.close()
        return rowsAffected > 0
    }

    fun deleteCategory(categoryName: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_CATEGORIES, "$COLUMN_CATEGORY_NAME = ?", arrayOf(categoryName))
    }


    // Update User Password (for Forgot Password)
    fun updatePassword(email: String, newPassword: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PASSWORD, newPassword)
        }
        val rowsAffected = db.update(TABLE_USERS, values, "$COLUMN_EMAIL = ?", arrayOf(email))
        db.close()
        return rowsAffected > 0
    }

    // Update user profile (excluding email)
    fun updateProfile(name: String, username: String, phone: String, email: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_USERNAME, username)
            put(COLUMN_PHONE, phone)
        }

        val result = db.update(TABLE_USERS, values, "$COLUMN_EMAIL = ?", arrayOf(email))
        db.close()
        return result > 0
    }

    // Save profile image as BLOB
    fun saveProfileImage(email: String, imageByteArray: ByteArray) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PROFILE_IMAGE, imageByteArray)
        }

        db.update(TABLE_USERS, values, "$COLUMN_EMAIL = ?", arrayOf(email))
        db.close()
    }

    // Fetch user data for the first letter of username and email
    fun getUserData(email: String): Pair<String?, String?> {
        val db = readableDatabase
        val query = "SELECT $COLUMN_USERNAME, $COLUMN_EMAIL FROM $TABLE_USERS WHERE $COLUMN_EMAIL = ?"
        val cursor = db.rawQuery(query, arrayOf(email))

        var username: String? = null
        var userEmail: String? = null

        if (cursor.moveToFirst()) {
            username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
            userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))
        }

        cursor.close()
        db.close()
        return Pair(username, userEmail)
    }

    // Check if the user exists in the database based on email
    fun isUserExists(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT 1 FROM $TABLE_USERS WHERE $COLUMN_EMAIL = ?", arrayOf(email))
        val userExists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return userExists
    }

    // Fetch all categories from table
    fun getAllCategories(): List<Category> {
        val categories = mutableListOf<Category>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COLUMN_CATEGORY_ID, $COLUMN_CATEGORY_NAME, $COLUMN_CATEGORY_IMAGE FROM $TABLE_CATEGORIES",
            null
        )

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_NAME))
            val imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_IMAGE))
            categories.add(Category(id, name, imagePath))
        }

        cursor.close()
        db.close()
        return categories
    }

    // Insert feedback with emoji and comment
    fun insertFeedback(emoji: String, comment: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FEEDBACK_EMOJI, emoji)
            put(COLUMN_FEEDBACK_COMMENT, comment)
        }
        val result = db.insert(TABLE_FEEDBACK, null, values)
        db.close()
        return result != -1L
    }

    // Retrieve all feedback entries
    fun getAllFeedback(): List<Pair<String, String>> {
        val feedbackList = mutableListOf<Pair<String, String>>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_FEEDBACK_EMOJI, $COLUMN_FEEDBACK_COMMENT FROM $TABLE_FEEDBACK", null)

        while (cursor.moveToNext()) {
            val emoji = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FEEDBACK_EMOJI))
            val comment = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FEEDBACK_COMMENT))
            feedbackList.add(Pair(emoji, comment))
        }

        cursor.close()
        db.close()
        return feedbackList
    }

    /**
     * Adds an item to the cart. If the item already exists, it updates the quantity.
     */
    fun addToCart(cartItem: CartItem) {
        val db = writableDatabase
        val existingItem = getCartItem(cartItem.name)

        if (existingItem != null) {
            updateCartItemQuantity(cartItem.name, existingItem.quantity + cartItem.quantity)
        } else {
            val values = ContentValues().apply {
                put(COLUMN_CART_NAME, cartItem.name)
                put(COLUMN_CART_PRICE, cartItem.price)
                put(COLUMN_CART_QUANTITY, cartItem.quantity) // ✅ Ensure quantity is inserted
                put(COLUMN_CART_TOPPINGS, cartItem.toppings.joinToString(","))
            }
            db.insert(TABLE_CART, null, values)
        }
    }


    /**
     * Retrieves all cart items from the database.
     */
    fun getAllCartItems(): MutableList<CartItem> {
        val cartList = mutableListOf<CartItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CART", null)

        while (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CART_NAME))
            val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_PRICE))
            val quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY))
            val toppings = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CART_TOPPINGS))
                ?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()

            cartList.add(CartItem(name, price, quantity, toppings))
        }
        cursor.close()
        db.close()
        return cartList
    }

    /**
     * Retrieves a single cart item by name.
     */
    fun getCartItem(name: String): CartItem? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CART, null, "$COLUMN_CART_NAME = ?",
            arrayOf(name), null, null, null
        )

        val cartItem: CartItem? = if (cursor.moveToFirst()) {
            val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_PRICE))
            val quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY))
            val toppingsString = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CART_TOPPINGS))
            val toppings = toppingsString.split(",").filter { it.isNotEmpty() }

            CartItem(name, price, quantity, toppings)
        } else {
            null
        }

        cursor.close()
        return cartItem
    }


    /**
     * Updates the quantity of an existing cart item.
     */
    fun updateCartItemQuantity(itemName: String, quantity: Int) {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put("$COLUMN_CART_QUANTITY", quantity)

        db.update("$TABLE_CART", values, "$COLUMN_CART_NAME=?", arrayOf(itemName))
        db.close()
    }

    /**
     * Removes an item from the cart.
     */
    fun removeFromCart(name: String) {
        val db = writableDatabase
        db.delete(TABLE_CART, "$COLUMN_CART_NAME = ?", arrayOf(name))
        db.close()
    }

    /**
     * Clears the entire cart.
     */
    fun clearCart() {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_CART")
        db.close()
        Log.d("Cart", "Cart Cleared!") // Debug log
    }


    fun addToFav(item: FavCartItem): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FAVORITE_NAME, item.name)
            put(COLUMN_FAVORITE_PRICE, item.price)
            put(COLUMN_FAVORITE_DESCRIPTION, item.description)
            put(COLUMN_FAVORITE_IMAGE, item.image)
        }

        return try {
            val result = db.insert(TABLE_FAVORITES, null, values)
            db.close()
            if (result == -1L) {
                Log.e("DatabaseHelper", "Failed to insert item into favorites")
                false
            } else {
                Log.d("DatabaseHelper", "Item added successfully to favorites: ${item.name}")
                true
            }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error inserting into favorites", e)
            false
        }
    }

    fun isSubcategoryFavorite(subcategoryId: Int): Boolean {
        val db = this.readableDatabase
        val query = "SELECT 1 FROM $TABLE_FAVORITES WHERE $COLUMN_FAVORITE_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(subcategoryId.toString()))

        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    fun getFavItems(): List<FavCartItem> {
        val favItems = mutableListOf<FavCartItem>()
        val db = readableDatabase
        val query = "SELECT * FROM $TABLE_FAVORITES"
        val cursor = db.rawQuery(query, null)
        try {

        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val name = cursor.getString(1)
            val price = cursor.getDouble(2)
            val description = cursor.getString(3)
            val image = cursor.getBlob(4)

            favItems.add(FavCartItem(id, name, price, description, image))
        }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            cursor.close()
        }
        return favItems // ✅ Return empty list if no data

    }

    fun removeFromFav(cartItemId: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(TABLE_FAVORITES, "$COLUMN_FAVORITE_ID = ?", arrayOf(cartItemId.toString()))
        db.close()
        return result > 0
    }

    fun insertTopping(toppingName: String, toppingPrice: Double, subcategoryId: Int): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TOPPING_NAME, toppingName)
            put(COLUMN_TOPPING_PRICE, toppingPrice)
            put(COLUMN_SUBCATEGORY_ID_FK, subcategoryId)
        }
        val result = db.insert(TABLE_TOPPINGS, null, values)
        db.close()
        return result != -1L
    }



    fun getToppingPrice(toppingName: String): Double? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_TOPPING_PRICE FROM $TABLE_TOPPINGS WHERE $COLUMN_TOPPING_NAME = ?", arrayOf(toppingName))

        var price: Double? = null
        if (cursor.moveToFirst()) {
            price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOPPING_PRICE))
        }
        cursor.close()
        db.close()
        return price
    }
    fun getToppingByName(toppingName: String, subcategoryId: Int): Topping? {
        val db = readableDatabase
        var topping: Topping? = null
        val query = "SELECT * FROM $TABLE_TOPPINGS WHERE $COLUMN_TOPPING_NAME = ? AND $COLUMN_SUBCATEGORY_ID_FK = ?"
        val cursor: Cursor? = db.rawQuery(query, arrayOf(toppingName, subcategoryId.toString()))

        try {
            if (cursor != null && cursor.moveToFirst()) {
                val idIndex = cursor.getColumnIndex(COLUMN_TOPPING_ID)
                val nameIndex = cursor.getColumnIndex(COLUMN_TOPPING_NAME)
                val priceIndex = cursor.getColumnIndex(COLUMN_TOPPING_PRICE)
                val subcatIndex = cursor.getColumnIndex(COLUMN_SUBCATEGORY_ID_FK)

                if (idIndex >= 0 && nameIndex >= 0 && priceIndex >= 0 && subcatIndex >= 0) {
                    topping = Topping(
                        cursor.getInt(idIndex),
                        cursor.getString(nameIndex),
                        cursor.getDouble(priceIndex),
                        cursor.getInt(subcatIndex)
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error fetching topping: ${e.message}")
        } finally {
            cursor?.close()
            db.close()
        }

        return topping
    }

    fun updateTopping(toppingId: Int, newToppingName: String, newToppingPrice: Double): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TOPPING_NAME, newToppingName)
            put(COLUMN_TOPPING_PRICE, newToppingPrice)
        }

        val result = db.update(TABLE_TOPPINGS, values, "$COLUMN_TOPPING_ID = ?", arrayOf(toppingId.toString()))
        db.close()
        return result > 0
    }

    fun deleteToppings(ToppingName: String, toppingId: Int): Boolean {
        val db = writableDatabase
        return try {
            val rowsDeleted = db.delete(
                TABLE_TOPPINGS,
                "$COLUMN_TOPPING_NAME = ? AND $COLUMN_SUBCATEGORY_ID_FK = ?",
                arrayOf(ToppingName, toppingId.toString())
            )
            rowsDeleted > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error deleting subcategory: ${e.message}")
            false
        } finally {
            db.close()
        }
    }


    fun getToppingsBySubcategory(subcategoryId: Int): List<Topping> {
        val toppingsList = mutableListOf<Topping>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TOPPINGS WHERE $COLUMN_SUBCATEGORY_ID_FK = ?",
            arrayOf(subcategoryId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val topping = Topping(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOPPING_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TOPPING_NAME)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOPPING_PRICE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_ID_FK))
                )
                toppingsList.add(topping)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return toppingsList
    }

    fun getAllSubcategories(): List<Subcategory> {
        val subcategoryList = mutableListOf<Subcategory>()
        val db = readableDatabase
        val cursor: Cursor? = db.rawQuery("SELECT * FROM $TABLE_SUBCATEGORY", null)

        try {
            while (cursor?.moveToNext() == true) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_PRICE))
                val categoryId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_ID_FK))
                val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_DESCRIPTION))
                val image = cursor.getBlob(cursor.getColumnIndexOrThrow(COLUMN_SUBCATEGORY_IMAGE))

                subcategoryList.add(Subcategory(id, name, categoryId, price, description, image))
            }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error fetching all subcategories: ${e.message}")
        } finally {
            cursor?.close()
            db.close()
        }
        return subcategoryList
    }

    fun insertOrder(userName: String, userEmail: String, items: String, totalPrice: Double, orderDate: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NAME, userName)
            put(COLUMN_USER_EMAIL, userEmail)
            put(COLUMN_ITEMS, items)
            put(COLUMN_TOTAL_PRICE, totalPrice)
            put(COLUMN_ORDER_DATE, orderDate)
        }
        db.insert(TABLE_ORDERS, null, values)
        db.close()
    }

    fun getOrdersByDate(orderDate: String): List<Order> {
        val orders = mutableListOf<Order>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ORDERS WHERE $COLUMN_ORDER_DATE = ?", arrayOf(orderDate))

        try {
            while (cursor.moveToNext()) {
                val order = Order(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ID)), // Corrected column name
                    userName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)), // Added missing userName
                    userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    items = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ITEMS)), // Added missing items
                    totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_PRICE)),
                    orderDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_DATE)) // Added missing orderDate
                )
                orders.add(order)
            }
        } finally {
            cursor.close()
            db.close()
        }

        return orders
    }
    fun getAllOrders(): List<Order> {
        val orders = mutableListOf<Order>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ORDERS", null)

        try {
            while (cursor.moveToNext()) {
                val order = Order(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ID)),
                    userName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                    userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    items = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ITEMS)),
                    totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_PRICE)),
                    orderDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_DATE))
                )
                orders.add(order)
            }
        } finally {
            cursor.close()
            db.close()
        }

        return orders
    }
    // ✅ Insert booking
    fun bookTable(tableNumber: Int, date: String, time: String, userEmail: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TABLE_NUMBER, tableNumber)
            put(COL_USER_EMAIL_FK, userEmail.lowercase()) // ensure consistent key
            put(COL_DATE, date)
            put(COL_TIME, time)
        }
        val result = db.insert(TABLE_BOOKINGS, null, values)
        db.close()
        return result != -1L
    }



    // ✅ Fetch all bookings with user details
    fun getAllBookings(): List<Booking> {
        val bookings = mutableListOf<Booking>()
        val db = readableDatabase

        val query = """
        SELECT b.$COL_BOOKING_ID, 
               b.$COL_TABLE_NUMBER, 
               b.$COL_DATE, 
               b.$COL_TIME,
               u.$COLUMN_NAME, 
               u.$COLUMN_EMAIL, 
               u.$COLUMN_PHONE
        FROM $TABLE_BOOKINGS b
        LEFT JOIN $TABLE_USERS u
        ON b.$COL_USER_EMAIL_FK = u.$COLUMN_EMAIL
        ORDER BY b.$COL_BOOKING_ID DESC
    """

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val booking = Booking(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_ID)),
                    tableNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TABLE_NUMBER)),
                    userName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)) ?: "Unknown",
                    userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)) ?: "N/A",
                    userPhone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)) ?: "N/A",
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    time = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME))
                )
                bookings.add(booking)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return bookings
    }

    data class Seat(
        val number: Int,
        var status: SeatStatus = SeatStatus.AVAILABLE
    )

    enum class SeatStatus {
        AVAILABLE,
        SELECTED,
        BOOKED
    }



    data class Booking(
        val id: Int,
        val tableNumber: Int,
        val userName: String,
        val userEmail: String,
        val userPhone: String,
        val date: String,
        val time: String
    )

    // Order Data Class
    data class Order(
        val id: Int,
        val userName: String,
        val userEmail: String,
        val items: String,
        val totalPrice: Double,
        val orderDate: String
    )

    // User data class to hold user information
    data class User(val name: String, val username: String, val phone: String, val email: String)

    // Subcategory Data Model
    data class Subcategory(
        val id: Int,
        val name: String,
        val categoryId: Int,
        val price: Double,
        val description: String,
        val image: ByteArray?,
        var isFavorite: Boolean = false // ✅ Track favorite status dynamically
    )

    // Feedback Data Model
    data class Feedback(val emoji: String, val comment: String)

    data class Topping(
        val id: Int,
        val name: String,
        val price: Double,
        val subcategoryId: Int
    )

    data class Bill(
        val id: Int,
        val customerName: String,
        val customerEmail: String,
        val items: String,
        val totalPrice: Double,
        val date: String
    )
    data class OrderDetails(val email: String, val orderId: Int, val totalPrice: Int)


}
