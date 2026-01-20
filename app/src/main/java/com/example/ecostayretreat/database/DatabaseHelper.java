package com.example.ecostayretreat.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.ecostayretreat.model.Activity;
import com.example.ecostayretreat.model.NatureReserve;
import com.example.ecostayretreat.model.Booking;
import com.example.ecostayretreat.model.Room;
import com.example.ecostayretreat.model.ActivityReservation;
import com.example.ecostayretreat.model.User;
import com.example.ecostayretreat.util.PasswordHasher; // Add this import

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "EcoStayRetreat.db";
    // Incremented version for schema change (added user profile fields)
    private static final int DATABASE_VERSION = 6;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_ROOMS = "rooms";
    public static final String TABLE_SERVICES = "services";
    public static final String TABLE_ATTRACTIONS = "attractions";
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String TABLE_SERVICE_RESERVATIONS = "service_reservations";

    // Common Column Names
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_IMAGE_URL = "image_url"; // New column

    // Users Table Columns
    public static final String COLUMN_USER_FULL_NAME = "full_name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_PHONE = "phone_number";
    public static final String COLUMN_USER_BIRTHDATE = "birthdate";
    public static final String COLUMN_USER_NATIONALITY = "nationality";
    public static final String COLUMN_USER_ADDRESS = "address";
    public static final String COLUMN_USER_PROFILE_PIC = "profile_picture_uri";

    // Rooms Table Columns
    public static final String COLUMN_ROOM_TYPE = "room_type";
    public static final String COLUMN_ROOM_PRICE_PER_NIGHT = "price_per_night";
    public static final String COLUMN_ROOM_AVAILABILITY = "availability";

    // Services Table Columns
    public static final String COLUMN_SERVICE_NAME = "service_name";

    // Bookings Table Columns
    public static final String COLUMN_BOOKING_USER_ID = "user_id";
    public static final String COLUMN_BOOKING_ROOM_ID = "room_id";
    public static final String COLUMN_BOOKING_CHECK_IN_DATE = "check_in_date";
    public static final String COLUMN_BOOKING_CHECK_OUT_DATE = "check_out_date";

    // Service Reservations Table Columns
    public static final String COLUMN_RESERVATION_USER_ID = "user_id";
    public static final String COLUMN_RESERVATION_SERVICE_ID = "service_id";
    public static final String COLUMN_RESERVATION_DATE = "reservation_date";
    public static final String COLUMN_RESERVATION_TIME = "reservation_time";

    // Attractions Table Columns
    public static final String COLUMN_ATTRACTION_NAME = "attraction_name";

    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_FULL_NAME + " TEXT NOT NULL,"
            + COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE,"
            + COLUMN_USER_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_USER_PHONE + " TEXT,"
            + COLUMN_USER_BIRTHDATE + " TEXT,"
            + COLUMN_USER_NATIONALITY + " TEXT,"
            + COLUMN_USER_ADDRESS + " TEXT,"
            + COLUMN_USER_PROFILE_PIC + " TEXT"
            + ")";

    private static final String CREATE_TABLE_ROOMS = "CREATE TABLE " + TABLE_ROOMS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ROOM_TYPE + " TEXT NOT NULL,"
            + COLUMN_DESCRIPTION + " TEXT,"
            + COLUMN_ROOM_PRICE_PER_NIGHT + " REAL NOT NULL,"
            + COLUMN_ROOM_AVAILABILITY + " INTEGER NOT NULL DEFAULT 1,"
            + COLUMN_IMAGE_URL + " TEXT"
            + ")";

    private static final String CREATE_TABLE_SERVICES = "CREATE TABLE " + TABLE_SERVICES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_SERVICE_NAME + " TEXT NOT NULL,"
            + COLUMN_DESCRIPTION + " TEXT,"
            + COLUMN_IMAGE_URL + " TEXT"
            + ")";

    private static final String CREATE_TABLE_ATTRACTIONS = "CREATE TABLE " + TABLE_ATTRACTIONS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ATTRACTION_NAME + " TEXT NOT NULL,"
            + COLUMN_DESCRIPTION + " TEXT,"
            + COLUMN_IMAGE_URL + " TEXT"
            + ")";

    private static final String CREATE_TABLE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_BOOKING_USER_ID + " INTEGER NOT NULL,"
            + COLUMN_BOOKING_ROOM_ID + " INTEGER NOT NULL,"
            + COLUMN_BOOKING_CHECK_IN_DATE + " TEXT NOT NULL,"
            + COLUMN_BOOKING_CHECK_OUT_DATE + " TEXT NOT NULL,"
            + "FOREIGN KEY(" + COLUMN_BOOKING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "),"
            + "FOREIGN KEY(" + COLUMN_BOOKING_ROOM_ID + ") REFERENCES " + TABLE_ROOMS + "(" + COLUMN_ID + ")"
            + ")";

    private static final String CREATE_TABLE_SERVICE_RESERVATIONS = "CREATE TABLE " + TABLE_SERVICE_RESERVATIONS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_RESERVATION_USER_ID + " INTEGER NOT NULL,"
            + COLUMN_RESERVATION_SERVICE_ID + " INTEGER NOT NULL,"
            + COLUMN_RESERVATION_DATE + " TEXT NOT NULL,"
            + COLUMN_RESERVATION_TIME + " TEXT NOT NULL,"
            + "FOREIGN KEY(" + COLUMN_RESERVATION_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "),"
            + "FOREIGN KEY(" + COLUMN_RESERVATION_SERVICE_ID + ") REFERENCES " + TABLE_SERVICES + "(" + COLUMN_ID + ")"
            + ")";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_ROOMS);
        db.execSQL(CREATE_TABLE_SERVICES);
        db.execSQL(CREATE_TABLE_ATTRACTIONS);
        db.execSQL(CREATE_TABLE_BOOKINGS);
        db.execSQL(CREATE_TABLE_SERVICE_RESERVATIONS);
        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SERVICE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTRACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SERVICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // --- Seed Rooms with detailed eco-friendly stays ---
        addRoom(db, "Mountain-View Cabin", 
            "A cozy 45m² cabin built with sustainable timber and eco-friendly materials. Features floor-to-ceiling windows with panoramic mountain views, a king-size bed with organic cotton linens, private bathroom with rain shower, mini kitchen, and a wood-burning fireplace. Perfect for couples seeking a romantic mountain retreat.", 
            45000.00, "room_cabin");
        addRoom(db, "Forest Eco-Pod", 
            "A unique 30m² geodesic dome experience nestled among ancient trees. This innovative structure features a transparent roof panel for stargazing, queen-size bed, en-suite composting toilet, solar-powered amenities, and a private deck. Ideal for nature lovers seeking an immersive forest experience.", 
            32000.00, "room_ecopod");
        addRoom(db, "Riverside Glamping Tent", 
            "A luxury 25m² safari-style tent positioned along the pristine riverbank. Features a king-size bed with premium bedding, private bathroom facilities, outdoor shower, furnished deck with river views, and complimentary kayak access. Perfect for adventurers who appreciate comfort.", 
            25000.00, "room_tent");
        addRoom(db, "Treehouse Suite", 
            "An elevated 55m² treehouse suite suspended 8 meters above the forest floor. Features two bedrooms, full bathroom, kitchenette, wrap-around balcony, and a rope bridge entrance. Built using reclaimed wood and solar panels. Ideal for families or groups seeking a unique eco-adventure.", 
            65000.00, "room_treehouse");

        // --- Seed Services/Activities with detailed descriptions ---
        addService(db, "Guided Mountain Hike", 
            "Join our certified naturalist guide for a 4-hour trek through the scenic mountain trails. The hike covers 8km of moderate terrain, passing through old-growth forest, alpine meadows, and culminating at Eagle Peak viewpoint. Includes packed lunch, water, and hiking poles. Suitable for all fitness levels. Duration: 4 hours. Group size: Max 8 guests.", 
            "activity_hike");
        addService(db, "Sustainability Workshop", 
            "Discover the secrets of sustainable living in this hands-on 2-hour workshop. Learn about composting, organic gardening, solar energy, and water conservation. Take home your own herb seedling and sustainability action plan. Held in our Eco-Learning Center. Suitable for all ages.", 
            "activity_workshop");
        addService(db, "Sunrise Bird-Watching Tour", 
            "Experience the dawn chorus with our expert ornithologist on this early morning expedition. Spot over 50 species including the rare Sri Lanka Blue Magpie, Ceylon Junglefowl, and migrating warblers. Includes binoculars, field guide, and hot breakfast upon return. Duration: 3 hours (5:30 AM start).", 
            "activity_birdwatching");
        addService(db, "Spa & Wellness Retreat", 
            "Indulge in a 2-hour holistic wellness experience featuring traditional Ayurvedic massage, herbal steam bath, and meditation session. All treatments use organic, locally-sourced ingredients. Includes herbal tea and relaxation time in our zen garden.", 
            "activity_spa");

        // --- Seed Attractions/Nature Reserves with detailed descriptions ---
        addAttraction(db, "Pine Ridge Forest Reserve", 
            "A 500-hectare protected wilderness known for its diverse flora and fauna. Home to over 200 bird species, 50 butterfly varieties, and endemic orchids. Features 15km of marked trails, observation platforms, and a research station. Open daily from 6 AM to 6 PM.", 
            "reserve_forest");
        addAttraction(db, "Whispering Falls", 
            "A magnificent 45-meter waterfall accessible via a scenic 2km hiking trail. The falls cascade into a natural swimming pool surrounded by ancient ferns and moss-covered rocks. Best visited in the morning when rainbows frequently appear. Swimming permitted in designated areas.", 
            "reserve_falls");
        addAttraction(db, "Eagle Peak Viewpoint", 
            "The highest accessible point in the region at 1,850 meters elevation. Offers 360-degree panoramic views of the valley, surrounding mountains, and on clear days, the distant ocean. Features a viewing platform, telescope station, and sunrise café. Best visited at dawn or dusk.", 
            "reserve_peak");
    }

    // Updated addRoom to accept imageUrl
    private void addRoom(SQLiteDatabase db, String type, String desc, double price, String imageUrl) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_TYPE, type);
        values.put(COLUMN_DESCRIPTION, desc);
        values.put(COLUMN_ROOM_PRICE_PER_NIGHT, price);
        values.put(COLUMN_ROOM_AVAILABILITY, 1);
        values.put(COLUMN_IMAGE_URL, imageUrl);
        db.insert(TABLE_ROOMS, null, values);
    }

    // Updated addService to accept imageUrl
    private void addService(SQLiteDatabase db, String name, String desc, String imageUrl) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SERVICE_NAME, name);
        values.put(COLUMN_DESCRIPTION, desc);
        values.put(COLUMN_IMAGE_URL, imageUrl);
        db.insert(TABLE_SERVICES, null, values);
    }

    private void addAttraction(SQLiteDatabase db, String name, String desc, String imageUrl) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ATTRACTION_NAME, name);
        values.put(COLUMN_DESCRIPTION, desc);
        values.put(COLUMN_IMAGE_URL, imageUrl);
        db.insert(TABLE_ATTRACTIONS, null, values);
    }

    // --- User Methods ---
    public boolean addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_PHONE, user.getPhoneNumber());
        values.put(COLUMN_USER_BIRTHDATE, user.getBirthdate());
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean doesUserExist(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_USER_EMAIL + " = ?", new String[]{email}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public User checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Hash the input password before checking
        String hashedPassword = PasswordHasher.hashPassword(password);
        if (hashedPassword == null) {
            return null;
        }

        String selection = COLUMN_USER_EMAIL + " = ? AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, hashedPassword};
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_BIRTHDATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NATIONALITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ADDRESS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_PIC))
            );
        }
        cursor.close();
        return user;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        String selection = COLUMN_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_BIRTHDATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NATIONALITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ADDRESS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_PIC))
            );
        }
        cursor.close();
        return user;
    }

    /**
     * Updates user profile information.
     * Only updates fields that are provided (non-null).
     * @param userId The ID of the user to update.
     * @param fullName Updated full name (null to skip).
     * @param phoneNumber Updated phone number (null to skip).
     * @param nationality Updated nationality (null to skip).
     * @param address Updated address (null to skip).
     * @param profilePictureUri Updated profile picture URI (null to skip).
     * @return true if update was successful.
     */
    public boolean updateUserProfile(int userId, String fullName, String phoneNumber, 
                                     String nationality, String address, String profilePictureUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        // Only update fields that are provided (non-null)
        if (fullName != null) {
            values.put(COLUMN_USER_FULL_NAME, fullName);
        }
        if (phoneNumber != null) {
            values.put(COLUMN_USER_PHONE, phoneNumber);
        }
        if (nationality != null) {
            values.put(COLUMN_USER_NATIONALITY, nationality);
        }
        if (address != null) {
            values.put(COLUMN_USER_ADDRESS, address);
        }
        if (profilePictureUri != null) {
            values.put(COLUMN_USER_PROFILE_PIC, profilePictureUri);
        }
        
        int result = db.update(TABLE_USERS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)});
        return result > 0;
    }



    // --- Room Methods ---
    public List<Room> getAllRooms() {
        List<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ROOMS, null);
        if (cursor.moveToFirst()) {
            do {
                Room room = new Room(
                    cursor.getInt(0), // id
                    cursor.getString(1), // roomType
                    cursor.getString(2), // description
                    cursor.getDouble(3), // pricePerNight
                    cursor.getInt(4), // availability
                    cursor.getString(5) // imageUrl
                );
                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return roomList;
    }

    public Room getRoomById(int roomId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ROOMS, null, COLUMN_ID + " = ?", new String[]{String.valueOf(roomId)}, null, null, null);
        Room room = null;
        if (cursor.moveToFirst()) {
            room = new Room(
                cursor.getInt(0),      // id
                cursor.getString(1),   // room_type
                cursor.getString(2),   // description
                cursor.getDouble(3),   // price_per_night
                cursor.getInt(4),      // availability
                cursor.getString(5)    // image_url
            );
        }
        cursor.close();
        return room;
    }

    // --- Booking Methods ---
    public boolean addBooking(int userId, int roomId, String checkIn, String checkOut) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_USER_ID, userId);
        values.put(COLUMN_BOOKING_ROOM_ID, roomId);
        values.put(COLUMN_BOOKING_CHECK_IN_DATE, checkIn);
        values.put(COLUMN_BOOKING_CHECK_OUT_DATE, checkOut);
        long result = db.insert(TABLE_BOOKINGS, null, values);
        return result != -1;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKINGS, null, COLUMN_BOOKING_USER_ID + " = ?", new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Booking booking = new Booking(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getString(3), cursor.getString(4));
                bookingList.add(booking);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookingList;
    }

    public List<Booking> getUpcomingBookingsByUserId(int userId) {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(new Date());

        String selection = COLUMN_BOOKING_USER_ID + " = ? AND " + COLUMN_BOOKING_CHECK_IN_DATE + " >= ?";
        String[] selectionArgs = {String.valueOf(userId), today};
        String orderBy = COLUMN_BOOKING_CHECK_IN_DATE + " ASC";

        Cursor cursor = db.query(TABLE_BOOKINGS, null, selection, selectionArgs, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                Booking booking = new Booking(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_USER_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_ROOM_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_CHECK_IN_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_CHECK_OUT_DATE))
                );
                bookingList.add(booking);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookingList;
    }

    // --- Add these new methods inside your DatabaseHelper class ---

    public Activity getServiceById(int serviceId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Activity activity = null;
        Cursor cursor = db.query(TABLE_SERVICES, null, COLUMN_ID + " = ?", new String[]{String.valueOf(serviceId)}, null, null, null);
        if (cursor.moveToFirst()) {
            activity = new Activity(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SERVICE_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL))
            );
        }
        cursor.close();
        return activity;
    }

    // --- Add this new method to your DatabaseHelper class ---
    public List<Activity> getAllServices() {
        List<Activity> activityList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SERVICES, null);
        if (cursor.moveToFirst()) {
            do {
                Activity activity = new Activity(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SERVICE_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL))
                );
                activityList.add(activity);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return activityList;
    }

    public List<ActivityReservation> getServiceReservationsByUserId(int userId) {
        List<ActivityReservation> reservationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SERVICE_RESERVATIONS, null, COLUMN_RESERVATION_USER_ID + " = ?", new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                ActivityReservation reservation = new ActivityReservation(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_USER_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_SERVICE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_TIME))
                );
                reservationList.add(reservation);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return reservationList;
    }

    // --- Add this new method inside your DatabaseHelper class ---
    /**
     * Checks if a specific room is available for a given date range.
     * This is the "server-side" validation to prevent double booking.
     * @param roomId The ID of the room to check.
     * @param checkInDate The proposed check-in $ in "YYYY-MM-DD" format.
     * @param checkOutDate The proposed check-out date in "YYYY-MM-DD" format.
     * @return true if the room has no conflicting bookings, false otherwise.
     */
    public boolean isRoomAvailable(int roomId, String checkInDate, String checkOutDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        // A conflict exists if an existing booking's start date is before the new checkout date,
        // AND its end date is after the new check-in date.
        String selection = COLUMN_BOOKING_ROOM_ID + " = ? AND " +
                COLUMN_BOOKING_CHECK_IN_DATE + " < ? AND " +
                COLUMN_BOOKING_CHECK_OUT_DATE + " > ?";
        String[] selectionArgs = {
                String.valueOf(roomId),
                checkOutDate,
                checkInDate
        };
        Cursor cursor = db.query(
                TABLE_BOOKINGS,
                new String[]{"COUNT(*)"},
                selection,
                selectionArgs,
                null,
                null,
                null
        );
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count == 0;
    }

    // --- Add this new method inside your DatabaseHelper class ---
    /**
     * Checks if a specific service is available for a given date and time slot.
     * Assumes a capacity of 1 for each service at a given time.
     * @param serviceId The ID of the service to check.
     * @param date The proposed date in "YYYY-MM-DD" format.
     * @param time The proposed time in "hh:mm a" format.
     * @return true if the service has no conflicting reservations, false otherwise.
     */
    public boolean isServiceSlotAvailable(int serviceId, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_RESERVATION_SERVICE_ID + " = ? AND " +
                COLUMN_RESERVATION_DATE + " = ? AND " +
                COLUMN_RESERVATION_TIME + " = ?";
        String[] selectionArgs = {
                String.valueOf(serviceId),
                date,
                time
        };
        Cursor cursor = db.query(
                TABLE_SERVICE_RESERVATIONS,
                new String[]{"COUNT(*)"},
                selection,
                selectionArgs,
                null,
                null,
                null
        );
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count == 0;
    }

    // --- ADD THIS NEW METHOD TO YOUR DatabaseHelper.java FILE ---
    public boolean updateUserName(int userId, String newFullName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, newFullName);

        // Updating row
        int result = db.update(TABLE_USERS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)});

        return result > 0;
    }
    // --- Add this new method inside your DatabaseHelper class ---
    public boolean addServiceReservation(int userId, int serviceId, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RESERVATION_USER_ID, userId);
        values.put(COLUMN_RESERVATION_SERVICE_ID, serviceId);
        values.put(COLUMN_RESERVATION_DATE, date);
        values.put(COLUMN_RESERVATION_TIME, time);
        long result = db.insert(TABLE_SERVICE_RESERVATIONS, null, values);
        return result != -1;
    }

    public List<ActivityReservation> getUpcomingServiceReservationsByUserId(int userId) {
        List<ActivityReservation> reservationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(new Date());

        String selection = COLUMN_RESERVATION_USER_ID + " = ? AND " + COLUMN_RESERVATION_DATE + " >= ?";
        String[] selectionArgs = {String.valueOf(userId), today};
        String orderBy = COLUMN_RESERVATION_DATE + " ASC";

        Cursor cursor = db.query(TABLE_SERVICE_RESERVATIONS, null, selection, selectionArgs, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                ActivityReservation reservation = new ActivityReservation(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_USER_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_SERVICE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESERVATION_TIME))
                );
                reservationList.add(reservation);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return reservationList;
    }

    public List<NatureReserve> getAllAttractions() {
        List<NatureReserve> natureReserveList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ATTRACTIONS, null);
        if (cursor.moveToFirst()) {
            do {
                NatureReserve natureReserve = new NatureReserve(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ATTRACTION_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL))
                );
                natureReserveList.add(natureReserve);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return natureReserveList;
    }

    public NatureReserve getAttractionById(int attractionId) {
        SQLiteDatabase db = this.getReadableDatabase();
        NatureReserve natureReserve = null;
        Cursor cursor = db.query(TABLE_ATTRACTIONS, null, COLUMN_ID + " = ?", new String[]{String.valueOf(attractionId)}, null, null, null);
        if (cursor.moveToFirst()) {
            natureReserve = new NatureReserve(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ATTRACTION_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL))
            );
        }
        cursor.close();
        return natureReserve;
    }
}
