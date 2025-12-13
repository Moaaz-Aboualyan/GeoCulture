package com.example.geoculture;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "geoculture.db";
    private static final int DATABASE_VERSION = 2;
    private final Context appContext;

    // User Preferences Table
    private static final String TABLE_USER_PREFS = "user_preferences";
    private static final String COL_PREF_KEY = "pref_key";
    private static final String COL_PREF_VALUE = "pref_value";

    // User Progress Table
    private static final String TABLE_USER_PROGRESS = "user_progress";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_COUNTRY_ID = "country_id";
    private static final String COL_LESSONS_COMPLETED = "lessons_completed";
    private static final String COL_QUIZZES_COMPLETED = "quizzes_completed";
    private static final String COL_IS_UNLOCKED = "is_unlocked";

    // User Stats Table
    private static final String TABLE_USER_STATS = "user_stats";
    private static final String COL_TOTAL_XP = "total_xp";
    private static final String COL_CURRENT_STREAK = "current_streak";
    private static final String COL_LAST_LOGIN = "last_login";
    private static final String COL_LONGEST_STREAK = "longest_streak";

    // Countries Table
    private static final String TABLE_COUNTRIES = "countries";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_REGION = "region";
    private static final String COL_LATITUDE = "latitude";
    private static final String COL_LONGITUDE = "longitude";
    private static final String COL_TOTAL_LESSONS = "total_lessons";
    private static final String COL_TOTAL_QUIZZES = "total_quizzes";

    // Lessons Table
    private static final String TABLE_LESSONS = "lessons";
    private static final String COL_LESSON_ID = "lesson_id";
    private static final String COL_LESSON_COUNTRY_ID = "country_id";
    private static final String COL_LESSON_TITLE = "title";
    private static final String COL_LESSON_CONTENT = "content";
    private static final String COL_LESSON_ORDER = "lesson_order";
    private static final String COL_XP_REWARD = "xp_reward";

    // Culture Facts Table
    private static final String TABLE_CULTURE_FACTS = "culture_facts";
    private static final String COL_FACT_ID = "fact_id";
    private static final String COL_FACT_COUNTRY_ID = "country_id";
    private static final String COL_FACT_TITLE = "title";
    private static final String COL_FACT_CONTENT = "content";

    // Quiz Questions Table
    private static final String TABLE_QUIZ = "quiz_questions";
    private static final String COL_QUIZ_ID = "quiz_id";
    private static final String COL_QUIZ_COUNTRY_ID = "country_id";
    private static final String COL_QUIZ_QUESTION = "question";
    private static final String COL_QUIZ_OPT_A = "option_a";
    private static final String COL_QUIZ_OPT_B = "option_b";
    private static final String COL_QUIZ_OPT_C = "option_c";
    private static final String COL_QUIZ_OPT_D = "option_d";
    private static final String COL_QUIZ_CORRECT = "correct_option"; // 1-4

    // Quiz Results Table
    private static final String TABLE_QUIZ_RESULTS = "quiz_results";
    private static final String COL_QR_USER_ID = "user_id";
    private static final String COL_QR_COUNTRY_ID = "country_id";
    private static final String COL_QR_SCORE = "score";
    private static final String COL_QR_PASSED = "passed";

    // Lesson Progress Table
    private static final String TABLE_LESSON_PROGRESS = "lesson_progress";
    private static final String COL_LP_USER_ID = "user_id";
    private static final String COL_LP_LESSON_ID = "lesson_id";
    private static final String COL_LP_COMPLETED = "completed";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USER_PREFS + " (" +
                COL_PREF_KEY + " TEXT PRIMARY KEY, " +
                COL_PREF_VALUE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_USER_PROGRESS + " (" +
                COL_USER_ID + " INTEGER, " +
                COL_COUNTRY_ID + " INTEGER, " +
                COL_LESSONS_COMPLETED + " INTEGER DEFAULT 0, " +
                COL_QUIZZES_COMPLETED + " INTEGER DEFAULT 0, " +
                COL_IS_UNLOCKED + " INTEGER DEFAULT 0, " +
                "PRIMARY KEY (" + COL_USER_ID + ", " + COL_COUNTRY_ID + "))");

        db.execSQL("CREATE TABLE " + TABLE_USER_STATS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY, " +
                COL_TOTAL_XP + " INTEGER DEFAULT 0, " +
                COL_CURRENT_STREAK + " INTEGER DEFAULT 0, " +
                COL_LAST_LOGIN + " TEXT, " +
                COL_LONGEST_STREAK + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_COUNTRIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_REGION + " TEXT, " +
                COL_LATITUDE + " REAL, " +
                COL_LONGITUDE + " REAL, " +
                COL_TOTAL_LESSONS + " INTEGER DEFAULT 0, " +
                COL_TOTAL_QUIZZES + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_LESSONS + " (" +
                COL_LESSON_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LESSON_COUNTRY_ID + " INTEGER, " +
                COL_LESSON_TITLE + " TEXT, " +
                COL_LESSON_CONTENT + " TEXT, " +
                COL_LESSON_ORDER + " INTEGER, " +
                COL_XP_REWARD + " INTEGER DEFAULT 10)");

        db.execSQL("CREATE TABLE " + TABLE_CULTURE_FACTS + " (" +
                COL_FACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FACT_COUNTRY_ID + " INTEGER, " +
                COL_FACT_TITLE + " TEXT, " +
                COL_FACT_CONTENT + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_QUIZ + " (" +
            COL_QUIZ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_QUIZ_COUNTRY_ID + " INTEGER, " +
            COL_QUIZ_QUESTION + " TEXT, " +
            COL_QUIZ_OPT_A + " TEXT, " +
            COL_QUIZ_OPT_B + " TEXT, " +
            COL_QUIZ_OPT_C + " TEXT, " +
            COL_QUIZ_OPT_D + " TEXT, " +
            COL_QUIZ_CORRECT + " INTEGER)");

        // Create Quiz Results Table
        db.execSQL("CREATE TABLE " + TABLE_QUIZ_RESULTS + " (" +
            COL_QR_USER_ID + " INTEGER, " +
            COL_QR_COUNTRY_ID + " INTEGER, " +
            COL_QR_SCORE + " INTEGER, " +
            COL_QR_PASSED + " INTEGER, " +
            "PRIMARY KEY (" + COL_QR_USER_ID + ", " + COL_QR_COUNTRY_ID + "))");

        // Create Lesson Progress Table
        db.execSQL("CREATE TABLE " + TABLE_LESSON_PROGRESS + " (" +
                COL_LP_USER_ID + " INTEGER, " +
                COL_LP_LESSON_ID + " INTEGER, " +
                COL_LP_COMPLETED + " INTEGER DEFAULT 0, " +
                "PRIMARY KEY (" + COL_LP_USER_ID + ", " + COL_LP_LESSON_ID + "))");

        // Initialize user stats
        ContentValues stats = new ContentValues();
        stats.put(COL_USER_ID, 1);
        stats.put(COL_TOTAL_XP, 0);
        stats.put(COL_CURRENT_STREAK, 0);
        stats.put(COL_LONGEST_STREAK, 0);
        db.insert(TABLE_USER_STATS, null, stats);

        // Populate Southeast Asia countries
        populateCountries(db);
        populateLessons(db);
        populateCultureFacts(db);
        populateQuizQuestions(db);
    }

    private void populateCountries(SQLiteDatabase db) {
        insertCountry(db, "Malaysia", "Southeast Asia", 4.2105, 101.9758, 5, 3);
        insertCountry(db, "Singapore", "Southeast Asia", 1.3521, 103.8198, 4, 2);
        insertCountry(db, "Indonesia", "Southeast Asia", -0.7893, 113.9213, 6, 3);
        insertCountry(db, "Philippines", "Southeast Asia", 12.8797, 121.7740, 5, 3);
    }

    private void insertCountry(SQLiteDatabase db, String name, String region, double lat, double lng, int lessons, int quizzes) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_REGION, region);
        values.put(COL_LATITUDE, lat);
        values.put(COL_LONGITUDE, lng);
        values.put(COL_TOTAL_LESSONS, lessons);
        values.put(COL_TOTAL_QUIZZES, quizzes);
        long id = db.insert(TABLE_COUNTRIES, null, values);

        // Unlock Malaysia by default
        if (name.equals("Malaysia")) {
            ContentValues progress = new ContentValues();
            progress.put(COL_USER_ID, 1);
            progress.put(COL_COUNTRY_ID, id);
            progress.put(COL_IS_UNLOCKED, 1);
            db.insert(TABLE_USER_PROGRESS, null, progress);
        }
    }

    private void populateLessons(SQLiteDatabase db) {
        // Malaysia lessons
        insertLesson(db, 1, "Introduction to Malaysia", "Malaysia is a Southeast Asian country known for its diverse culture, tropical climate, and vibrant cities. The capital is Kuala Lumpur, home to the iconic Petronas Twin Towers.", 1, 10);
        insertLesson(db, 1, "Malaysian Cuisine", "Malaysian food is a delicious fusion of Malay, Chinese, and Indian influences. Popular dishes include Nasi Lemak, Satay, and Roti Canai.", 2, 10);
        insertLesson(db, 1, "Festivals in Malaysia", "Malaysia celebrates various festivals including Hari Raya, Chinese New Year, Deepavali, and Christmas, reflecting its multicultural society.", 3, 15);
        insertLesson(db, 1, "Traditional Arts", "Traditional Malaysian arts include wayang kulit (shadow puppetry), batik making, and traditional dance forms like Joget and Zapin.", 4, 15);
        insertLesson(db, 1, "Geography and Nature", "Malaysia comprises two regions: Peninsular Malaysia and East Malaysia on Borneo. It boasts ancient rainforests, beautiful beaches, and unique wildlife.", 5, 20);

        // Singapore lessons
        insertLesson(db, 2, "Introduction to Singapore", "Singapore is a modern city-state known for its cleanliness, efficiency, and cultural diversity. Despite its small size, it's a global financial hub.", 1, 10);
        insertLesson(db, 2, "Singaporean Food Culture", "Hawker centers are the heart of Singaporean food culture, offering dishes like Hainanese Chicken Rice, Laksa, and Chili Crab at affordable prices.", 2, 10);
        insertLesson(db, 2, "Multiculturalism", "Singapore's population consists of Chinese, Malay, Indian, and other ethnicities, creating a unique blend of languages, religions, and traditions.", 3, 15);
        insertLesson(db, 2, "Modern Singapore", "From Marina Bay Sands to Gardens by the Bay, Singapore showcases stunning modern architecture alongside preserved heritage sites.", 4, 15);

        // Indonesia lessons
        insertLesson(db, 3, "Introduction to Indonesia", "Indonesia is the world's largest archipelago with over 17,000 islands. It's home to diverse cultures, languages, and stunning natural landscapes.", 1, 10);
        insertLesson(db, 3, "Indonesian Culture", "Indonesia has hundreds of ethnic groups, each with unique traditions. Javanese and Balinese cultures are particularly well-known worldwide.", 2, 10);
        insertLesson(db, 3, "Indonesian Cuisine", "Indonesian food is rich in flavors with dishes like Nasi Goreng, Rendang, Satay, and Gado-Gado being favorites across the archipelago.", 3, 15);
        insertLesson(db, 3, "Traditional Arts", "Indonesia is famous for Batik textiles, Gamelan music, traditional dance forms like Legong, and the ancient temple of Borobudur.", 4, 15);
        insertLesson(db, 3, "Natural Wonders", "From Komodo dragons to orangutans, Indonesia's biodiversity is remarkable. It features volcanoes, beaches, and coral reefs.", 5, 20);
        insertLesson(db, 3, "Religious Harmony", "Indonesia, though predominantly Muslim, showcases religious diversity with Hindu temples in Bali and Buddhist monuments like Borobudur.", 6, 20);

        // Philippines lessons
        insertLesson(db, 4, "Introduction to Philippines", "The Philippines is an archipelago of over 7,000 islands in Southeast Asia, known for its friendly people, beautiful beaches, and Spanish colonial history.", 1, 10);
        insertLesson(db, 4, "Filipino Culture", "Filipino culture is a unique blend of indigenous, Spanish, and American influences, creating warm hospitality and strong family values.", 2, 10);
        insertLesson(db, 4, "Filipino Cuisine", "Filipino food includes dishes like Adobo, Sinigang, Lechon, and Halo-Halo, combining sweet, sour, and savory flavors.", 3, 15);
        insertLesson(db, 4, "Festivals", "The Philippines is known for colorful festivals like Sinulog, Ati-Atihan, and Pahiyas, celebrating saints and harvests with parades and dancing.", 4, 15);
        insertLesson(db, 4, "Natural Beauty", "The Philippines offers stunning destinations like Palawan, Boracay, and the Chocolate Hills, attracting travelers worldwide.", 5, 20);
    }

    private void insertLesson(SQLiteDatabase db, int countryId, String title, String content, int order, int xp) {
        ContentValues values = new ContentValues();
        values.put(COL_LESSON_COUNTRY_ID, countryId);
        values.put(COL_LESSON_TITLE, title);
        values.put(COL_LESSON_CONTENT, content);
        values.put(COL_LESSON_ORDER, order);
        values.put(COL_XP_REWARD, xp);
        db.insert(TABLE_LESSONS, null, values);
    }

    private void populateCultureFacts(SQLiteDatabase db) {
        // Malaysia facts
        insertCultureFact(db, 1, "The Petronas Towers", "The Petronas Twin Towers in Kuala Lumpur were the tallest buildings in the world from 1998 to 2004. These iconic towers represent Malaysia's rapid development and feature a sky bridge connecting the two towers at the 41st and 42nd floors.");
        insertCultureFact(db, 1, "Multicultural Harmony", "Malaysia is home to three major ethnic groups: Malays, Chinese, and Indians. This diversity is celebrated through various festivals, languages, and cuisines, making Malaysia a vibrant melting pot of cultures.");
        insertCultureFact(db, 1, "Rainforest Heritage", "Malaysia's rainforests are over 130 million years old, making them some of the oldest in the world. Taman Negara National Park offers a glimpse into this ancient ecosystem with its canopy walkways and diverse wildlife.");

        // Singapore facts
        insertCultureFact(db, 2, "Garden City", "Singapore is known as a 'Garden City' with over 50% of its land covered by greenery. The Gardens by the Bay features futuristic Supertrees and climate-controlled conservatories showcasing plants from around the world.");
        insertCultureFact(db, 2, "Multilingual Nation", "Singapore has four official languages: English, Mandarin, Malay, and Tamil. Many Singaporeans speak 'Singlish,' a unique English-based creole incorporating words from various languages.");
        insertCultureFact(db, 2, "Merlion Symbol", "The Merlion, a mythical creature with a lion's head and fish body, is Singapore's national symbol. It represents the city's origins as a fishing village and its original name, Singapura, meaning 'Lion City.'");

        // Indonesia facts
        insertCultureFact(db, 3, "Island Nation", "Indonesia consists of over 17,000 islands, making it the world's largest archipelago. Only about 6,000 of these islands are inhabited, offering incredible diversity in geography and culture.");
        insertCultureFact(db, 3, "Komodo Dragons", "Indonesia is the only place in the world where you can find Komodo dragons in the wild. These massive lizards can grow up to 10 feet long and are found on Komodo Island and nearby islands in eastern Indonesia.");
        insertCultureFact(db, 3, "Borobudur Temple", "Borobudur in Central Java is the world's largest Buddhist temple, built in the 9th century. This massive monument features 2,672 relief panels and 504 Buddha statues, making it a UNESCO World Heritage Site.");

        // Philippines facts
        insertCultureFact(db, 4, "Jeepney Culture", "Jeepneys are colorful, decorated vehicles that serve as the most popular means of public transportation in the Philippines. Originally made from US military jeeps left after WWII, they're now an iconic symbol of Filipino culture.");
        insertCultureFact(db, 4, "Tarsier Conservation", "The Philippine tarsier is one of the world's smallest primates, fitting in the palm of your hand. These endangered creatures have huge eyes and can rotate their heads 180 degrees.");
        insertCultureFact(db, 4, "Rice Terraces", "The Banaue Rice Terraces, carved into the mountains of Ifugao over 2,000 years ago, are often called the 'Eighth Wonder of the World.' These terraces showcase the engineering ingenuity of ancient Filipinos.");
    }

    private void populateQuizQuestions(SQLiteDatabase db) {
        // Malaysia
        insertQuizQuestion(db, 1, "What is the capital city of Malaysia?", "Kuala Lumpur", "Penang", "Johor Bahru", "Kuching", 1);
        insertQuizQuestion(db, 1, "Which dish is often considered Malaysia's national dish?", "Nasi Lemak", "Pho", "Pad Thai", "Bibimbap", 1);
        insertQuizQuestion(db, 1, "Which twin towers are iconic in Malaysia?", "Petronas Towers", "Marina Bay Sands", "Burj Khalifa", "Taipei 101", 1);
        insertQuizQuestion(db, 1, "Malaysia's culture is a blend of Malay, Chinese, and which other major group?", "Indian", "Arabic", "Portuguese", "Spanish", 1);
        insertQuizQuestion(db, 1, "Taman Negara is famous for being one of the world's oldest what?", "Rainforests", "Deserts", "Glaciers", "Canyons", 1);

        // Singapore
        insertQuizQuestion(db, 2, "What type of food hubs are central to Singaporean cuisine?", "Hawker centres", "Food trucks", "Night markets", "Michelin restaurants", 1);
        insertQuizQuestion(db, 2, "How many official languages does Singapore have?", "Four", "One", "Two", "Three", 1);
        insertQuizQuestion(db, 2, "Which landmark features Supertrees?", "Gardens by the Bay", "Botanic Gardens", "Sentosa", "East Coast Park", 1);
        insertQuizQuestion(db, 2, "What mythical creature is Singapore's symbol?", "Merlion", "Dragon", "Phoenix", "Griffin", 1);
        insertQuizQuestion(db, 2, "Singapore is renowned for being particularly what?", "Clean and efficient", "Mountainous", "Cold", "Agrarian", 1);

        // Indonesia
        insertQuizQuestion(db, 3, "Rendang and Nasi Goreng are foods from which country?", "Indonesia", "Malaysia", "Thailand", "Vietnam", 1);
        insertQuizQuestion(db, 3, "How many islands make up Indonesia (approximately)?", "Over 17,000", "About 700", "Under 100", "About 1,000", 1);
        insertQuizQuestion(db, 3, "Which ancient temple is in Central Java?", "Borobudur", "Angkor Wat", "Bagan", "Shwedagon", 1);
        insertQuizQuestion(db, 3, "Komodo dragons are native to which country?", "Indonesia", "Philippines", "India", "China", 1);
        insertQuizQuestion(db, 3, "Batik textiles and Gamelan music come from which culture?", "Indonesian", "Japanese", "Korean", "Filipino", 1);

        // Philippines
        insertQuizQuestion(db, 4, "What vehicle is iconic in Filipino transport?", "Jeepney", "Tuk-tuk", "Rickshaw", "Double-decker bus", 1);
        insertQuizQuestion(db, 4, "The Philippines has how many islands (approx.)?", "Over 7,000", "500", "70", "1,500", 1);
        insertQuizQuestion(db, 4, "Which dessert mixes shaved ice, milk, and toppings?", "Halo-Halo", "Gelato", "Mochi", "Baklava", 1);
        insertQuizQuestion(db, 4, "Which terraces are called the 'Eighth Wonder of the World'?", "Banaue Rice Terraces", "Machu Picchu", "Rice Terraces of Bohol", "Terraces of Sapa", 1);
        insertQuizQuestion(db, 4, "Filipino culture is a blend of indigenous, Spanish, and which other major influence?", "American", "Russian", "Persian", "German", 1);
    }

    private void insertCultureFact(SQLiteDatabase db, int countryId, String title, String content) {
        ContentValues values = new ContentValues();
        values.put(COL_FACT_COUNTRY_ID, countryId);
        values.put(COL_FACT_TITLE, title);
        values.put(COL_FACT_CONTENT, content);
        db.insert(TABLE_CULTURE_FACTS, null, values);
    }

    private void insertQuizQuestion(SQLiteDatabase db, int countryId, String question,
                                    String optA, String optB, String optC, String optD, int correct) {
        ContentValues values = new ContentValues();
        values.put(COL_QUIZ_COUNTRY_ID, countryId);
        values.put(COL_QUIZ_QUESTION, question);
        values.put(COL_QUIZ_OPT_A, optA);
        values.put(COL_QUIZ_OPT_B, optB);
        values.put(COL_QUIZ_OPT_C, optC);
        values.put(COL_QUIZ_OPT_D, optD);
        values.put(COL_QUIZ_CORRECT, correct);
        db.insert(TABLE_QUIZ, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PREFS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_STATS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COUNTRIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LESSONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CULTURE_FACTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZ);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZ_RESULTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LESSON_PROGRESS);
        onCreate(db);
    }

    // User Preference Methods
    public void savePreference(String key, String value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PREF_KEY, key);
        values.put(COL_PREF_VALUE, value);
        db.insertWithOnConflict(TABLE_USER_PREFS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public String getPreference(String key, String defaultValue) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER_PREFS, new String[]{COL_PREF_VALUE},
                COL_PREF_KEY + "=?", new String[]{key}, null, null, null);
        String value = defaultValue;
        if (cursor.moveToFirst()) {
            value = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return value;
    }

    // User Stats Methods
    public int getTotalXP() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER_STATS, new String[]{COL_TOTAL_XP},
                COL_USER_ID + "=?", new String[]{"1"}, null, null, null);
        int xp = 0;
        if (cursor.moveToFirst()) {
            xp = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return xp;
    }

    public void addXP(int xpToAdd) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_USER_STATS + " SET " + COL_TOTAL_XP + " = " + COL_TOTAL_XP + " + ? WHERE " + COL_USER_ID + " = 1", new Object[]{xpToAdd});
        db.close();
    }

    public int getCurrentStreak() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER_STATS, new String[]{COL_CURRENT_STREAK},
                COL_USER_ID + "=?", new String[]{"1"}, null, null, null);
        int streak = 0;
        if (cursor.moveToFirst()) {
            streak = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return streak;
    }

    public void updateStreak() {
        SQLiteDatabase db = this.getWritableDatabase();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        Cursor cursor = db.query(TABLE_USER_STATS, new String[]{COL_LAST_LOGIN, COL_CURRENT_STREAK, COL_LONGEST_STREAK},
                COL_USER_ID + "=?", new String[]{"1"}, null, null, null);

        if (cursor.moveToFirst()) {
            String lastLogin = cursor.getString(0);
            int currentStreak = cursor.getInt(1);
            int longestStreak = cursor.getInt(2);

            if (lastLogin == null || !lastLogin.equals(today)) {
                // Calculate if streak continues
                if (lastLogin != null && isConsecutiveDay(lastLogin, today)) {
                    currentStreak++;
                } else if (lastLogin != null && !lastLogin.equals(today)) {
                    currentStreak = 1;
                } else if (lastLogin == null) {
                    currentStreak = 1;
                }

                if (currentStreak > longestStreak) {
                    longestStreak = currentStreak;
                }

                ContentValues values = new ContentValues();
                values.put(COL_LAST_LOGIN, today);
                values.put(COL_CURRENT_STREAK, currentStreak);
                values.put(COL_LONGEST_STREAK, longestStreak);
                db.update(TABLE_USER_STATS, values, COL_USER_ID + "=?", new String[]{"1"});
            }
        }
        cursor.close();
        db.close();
    }

    private boolean isConsecutiveDay(String lastLogin, String today) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date last = sdf.parse(lastLogin);
            Date current = sdf.parse(today);
            long diff = current.getTime() - last.getTime();
            long daysDiff = diff / (1000 * 60 * 60 * 24);
            return daysDiff == 1;
        } catch (Exception e) {
            return false;
        }
    }

    // Country Methods
    public List<Country> getAllCountries() {
        List<Country> countries = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COUNTRIES, null);

        if (cursor.moveToFirst()) {
            do {
                Country country = new Country();
                country.id = cursor.getInt(0);
                country.name = cursor.getString(1);
                country.region = cursor.getString(2);
                country.latitude = cursor.getDouble(3);
                country.longitude = cursor.getDouble(4);
                country.totalLessons = cursor.getInt(5);
                country.totalQuizzes = cursor.getInt(6);
                country.isUnlocked = isCountryUnlocked(country.id);
                countries.add(country);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return countries;
    }

    public boolean isCountryUnlocked(int countryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER_PROGRESS, new String[]{COL_IS_UNLOCKED},
                COL_USER_ID + "=? AND " + COL_COUNTRY_ID + "=?",
                new String[]{"1", String.valueOf(countryId)}, null, null, null);
        boolean unlocked = false;
        if (cursor.moveToFirst()) {
            unlocked = cursor.getInt(0) == 1;
        }
        cursor.close();
        db.close();
        return unlocked;
    }

    public void unlockCountry(int countryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_ID, 1);
        values.put(COL_COUNTRY_ID, countryId);
        values.put(COL_IS_UNLOCKED, 1);
        db.insertWithOnConflict(TABLE_USER_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public List<Lesson> getLessonsForCountry(int countryId) {
        List<Lesson> lessons = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_LESSONS, null,
                COL_LESSON_COUNTRY_ID + "=?", new String[]{String.valueOf(countryId)},
                null, null, COL_LESSON_ORDER + " ASC");

        if (cursor.moveToFirst()) {
            do {
                Lesson lesson = new Lesson();
                lesson.id = cursor.getInt(0);
                lesson.countryId = cursor.getInt(1);
                lesson.title = cursor.getString(2);
                lesson.content = cursor.getString(3);
                lesson.order = cursor.getInt(4);
                lesson.xpReward = cursor.getInt(5);
                lesson.isCompleted = isLessonCompleted(lesson.id);
                lesson.isUnlocked = isLessonUnlocked(lesson.id, countryId);
                lessons.add(lesson);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lessons;
    }

    public boolean areAllLessonsCompleted(int countryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_LESSONS, new String[]{COL_LESSON_ID},
                COL_LESSON_COUNTRY_ID + "=?", new String[]{String.valueOf(countryId)},
                null, null, null);
        boolean allDone = true;
        if (cursor.moveToFirst()) {
            do {
                int lessonId = cursor.getInt(0);
                if (!isLessonCompleted(lessonId)) {
                    allDone = false;
                    break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return allDone;
    }

    public Lesson getLessonById(int lessonId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_LESSONS, null,
                COL_LESSON_ID + "=?", new String[]{String.valueOf(lessonId)},
                null, null, null);

        Lesson lesson = null;
        if (cursor.moveToFirst()) {
            lesson = new Lesson();
            lesson.id = cursor.getInt(0);
            lesson.countryId = cursor.getInt(1);
            lesson.title = cursor.getString(2);
            lesson.content = cursor.getString(3);
            lesson.order = cursor.getInt(4);
            lesson.xpReward = cursor.getInt(5);
            lesson.isCompleted = isLessonCompleted(lesson.id);
            lesson.isUnlocked = isLessonUnlocked(lesson.id, lesson.countryId);
        }
        cursor.close();
        db.close();
        return lesson;
    }

    public CultureFact getRandomCultureFact() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CULTURE_FACTS + " ORDER BY RANDOM() LIMIT 1", null);
        CultureFact fact = null;
        if (cursor.moveToFirst()) {
            fact = new CultureFact();
            fact.id = cursor.getInt(0);
            fact.countryId = cursor.getInt(1);
            fact.title = cursor.getString(2);
            fact.content = cursor.getString(3);
            
            // Fetch country name
            Cursor countryCursor = db.query(TABLE_COUNTRIES, new String[]{COL_NAME},
                    COL_ID + "=?", new String[]{String.valueOf(fact.countryId)}, null, null, null);
            if (countryCursor.moveToFirst()) {
                fact.countryName = countryCursor.getString(0);
            }
            countryCursor.close();
        }
        cursor.close();
        db.close();
        return fact;
    }

    // Lesson Progress Methods
    public boolean isLessonCompleted(int lessonId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_LESSON_PROGRESS, new String[]{COL_LP_COMPLETED},
                COL_LP_USER_ID + "=? AND " + COL_LP_LESSON_ID + "=?",
                new String[]{"1", String.valueOf(lessonId)}, null, null, null);
        boolean completed = false;
        if (cursor.moveToFirst()) {
            completed = cursor.getInt(0) == 1;
        }
        cursor.close();
        db.close();
        return completed;
    }

    public boolean isLessonUnlocked(int lessonId, int countryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        // Get lesson order
        Cursor lessonCursor = db.query(TABLE_LESSONS, new String[]{COL_LESSON_ORDER},
                COL_LESSON_ID + "=?", new String[]{String.valueOf(lessonId)}, null, null, null);
        
        if (!lessonCursor.moveToFirst()) {
            lessonCursor.close();
            db.close();
            return false;
        }
        
        int lessonOrder = lessonCursor.getInt(0);
        lessonCursor.close();
        
        if (lessonOrder == 1) {
            db.close();
            return true; // First lesson always unlocked
        }
        
        // Check if previous lesson is completed
        Cursor prevLessonCursor = db.query(TABLE_LESSONS, new String[]{COL_LESSON_ID},
                COL_LESSON_COUNTRY_ID + "=? AND " + COL_LESSON_ORDER + "=?",
                new String[]{String.valueOf(countryId), String.valueOf(lessonOrder - 1)},
                null, null, null);
        
        if (prevLessonCursor.moveToFirst()) {
            int prevLessonId = prevLessonCursor.getInt(0);
            prevLessonCursor.close();
            boolean unlocked = isLessonCompleted(prevLessonId);
            db.close();
            return unlocked;
        }
        
        prevLessonCursor.close();
        db.close();
        return false;
    }

    public void completeLesson(int lessonId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_LP_USER_ID, 1);
        values.put(COL_LP_LESSON_ID, lessonId);
        values.put(COL_LP_COMPLETED, 1);
        db.insertWithOnConflict(TABLE_LESSON_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    // Quiz Methods
    public List<QuizQuestion> getQuizQuestions(int countryId) {
        List<QuizQuestion> questions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_QUIZ, null,
                COL_QUIZ_COUNTRY_ID + "=?", new String[]{String.valueOf(countryId)},
                null, null, null);
        if (cursor.moveToFirst()) {
            do {
                QuizQuestion q = new QuizQuestion();
                q.id = cursor.getInt(0);
                q.countryId = cursor.getInt(1);
                q.question = cursor.getString(2);
                q.optionA = cursor.getString(3);
                q.optionB = cursor.getString(4);
                q.optionC = cursor.getString(5);
                q.optionD = cursor.getString(6);
                q.correctOption = cursor.getInt(7);
                questions.add(q);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return questions;
    }

    public void saveQuizResult(int countryId, int score, boolean passed) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_QR_USER_ID, 1);
        values.put(COL_QR_COUNTRY_ID, countryId);
        values.put(COL_QR_SCORE, score);
        values.put(COL_QR_PASSED, passed ? 1 : 0);
        db.insertWithOnConflict(TABLE_QUIZ_RESULTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public boolean isQuizPassed(int countryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_QUIZ_RESULTS, new String[]{COL_QR_PASSED},
                COL_QR_USER_ID + "=? AND " + COL_QR_COUNTRY_ID + "=?",
                new String[]{"1", String.valueOf(countryId)}, null, null, null);
        boolean passed = false;
        if (cursor.moveToFirst()) {
            passed = cursor.getInt(0) == 1;
        }
        cursor.close();
        db.close();
        return passed;
    }

    // Backup and restore
    public String exportProgressToFile() {
        SQLiteDatabase db = getReadableDatabase();
        try {
            JSONObject root = new JSONObject();
            root.put("prefs", snapshotPreferences(db));
            root.put("stats", snapshotStats(db));
            root.put("countries", snapshotUserProgress(db));
            root.put("lessons", snapshotLessonProgress(db));
            root.put("quizzes", snapshotQuizResults(db));

            byte[] data = root.toString(2).getBytes(StandardCharsets.UTF_8);
            String filename = "progress_backup.json";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/json");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = appContext.getContentResolver()
                        .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    db.close();
                    return null;
                }
                try (OutputStream os = appContext.getContentResolver().openOutputStream(uri)) {
                    if (os == null) {
                        db.close();
                        return null;
                    }
                    os.write(data);
                    os.flush();
                }
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                appContext.getContentResolver().update(uri, values, null, null);
                db.close();
                return Environment.DIRECTORY_DOWNLOADS + "/" + filename;
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                File out = new File(dir, filename);
                writeFile(out, new String(data, StandardCharsets.UTF_8));
                db.close();
                return out.getAbsolutePath();
            }
        } catch (Exception e) {
            db.close();
            return null;
        }
    }

    public boolean importProgressFromFile() {
        File in = new File(appContext.getFilesDir(), "progress_backup.json");
        if (!in.exists()) return false;

        try {
            String json = readFile(in);
            return importProgressFromJson(json);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean importProgressFromJson(String json) {
        if (json == null || json.isEmpty()) return false;
        try {
            JSONObject root = new JSONObject(json);
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                clearProgressInternal(db, true);

                JSONObject stats = root.optJSONObject("stats");
                if (stats != null) applyStats(db, stats);

                JSONArray prefs = root.optJSONArray("prefs");
                if (prefs != null) applyPreferences(db, prefs);

                JSONArray countries = root.optJSONArray("countries");
                if (countries != null) applyUserProgress(db, countries);

                JSONArray lessons = root.optJSONArray("lessons");
                if (lessons != null) applyLessonProgress(db, lessons);

                JSONArray quizzes = root.optJSONArray("quizzes");
                if (quizzes != null) applyQuizResults(db, quizzes);

                ensureMalaysiaUnlocked(db);

                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
                db.close();
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void clearAllProgress() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            clearProgressInternal(db, false);
            ensureMalaysiaUnlocked(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    private void clearProgressInternal(SQLiteDatabase db, boolean clearPreferences) {
        db.delete(TABLE_USER_PROGRESS, null, null);
        db.delete(TABLE_LESSON_PROGRESS, null, null);
        db.delete(TABLE_QUIZ_RESULTS, null, null);

        ContentValues stats = new ContentValues();
        stats.put(COL_TOTAL_XP, 0);
        stats.put(COL_CURRENT_STREAK, 0);
        stats.put(COL_LONGEST_STREAK, 0);
        stats.putNull(COL_LAST_LOGIN);
        db.update(TABLE_USER_STATS, stats, COL_USER_ID + "=?", new String[]{"1"});

        if (clearPreferences) {
            db.delete(TABLE_USER_PREFS, null, null);
        }
    }

    private JSONArray snapshotPreferences(SQLiteDatabase db) throws Exception {
        JSONArray arr = new JSONArray();
        Cursor cursor = db.query(TABLE_USER_PREFS, null, null, null, null, null, null);
        while (cursor.moveToNext()) {
            JSONObject obj = new JSONObject();
            obj.put("key", cursor.getString(cursor.getColumnIndexOrThrow(COL_PREF_KEY)));
            obj.put("value", cursor.getString(cursor.getColumnIndexOrThrow(COL_PREF_VALUE)));
            arr.put(obj);
        }
        cursor.close();
        return arr;
    }

    private JSONObject snapshotStats(SQLiteDatabase db) throws Exception {
        JSONObject obj = new JSONObject();
        Cursor cursor = db.query(TABLE_USER_STATS, null, COL_USER_ID + "=?", new String[]{"1"}, null, null, null);
        if (cursor.moveToFirst()) {
            obj.put("total_xp", cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL_XP)));
            obj.put("current_streak", cursor.getInt(cursor.getColumnIndexOrThrow(COL_CURRENT_STREAK)));
            obj.put("longest_streak", cursor.getInt(cursor.getColumnIndexOrThrow(COL_LONGEST_STREAK)));
            obj.put("last_login", cursor.getString(cursor.getColumnIndexOrThrow(COL_LAST_LOGIN)));
        }
        cursor.close();
        return obj;
    }

    private JSONArray snapshotUserProgress(SQLiteDatabase db) throws Exception {
        JSONArray arr = new JSONArray();
        Cursor cursor = db.query(TABLE_USER_PROGRESS, null, COL_USER_ID + "=?", new String[]{"1"}, null, null, null);
        while (cursor.moveToNext()) {
            JSONObject obj = new JSONObject();
            obj.put("country_id", cursor.getInt(cursor.getColumnIndexOrThrow(COL_COUNTRY_ID)));
            obj.put("lessons_completed", cursor.getInt(cursor.getColumnIndexOrThrow(COL_LESSONS_COMPLETED)));
            obj.put("quizzes_completed", cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUIZZES_COMPLETED)));
            obj.put("is_unlocked", cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_UNLOCKED)));
            arr.put(obj);
        }
        cursor.close();
        return arr;
    }

    private JSONArray snapshotLessonProgress(SQLiteDatabase db) throws Exception {
        JSONArray arr = new JSONArray();
        Cursor cursor = db.query(TABLE_LESSON_PROGRESS, null, COL_LP_USER_ID + "=?", new String[]{"1"}, null, null, null);
        while (cursor.moveToNext()) {
            JSONObject obj = new JSONObject();
            obj.put("lesson_id", cursor.getInt(cursor.getColumnIndexOrThrow(COL_LP_LESSON_ID)));
            obj.put("completed", cursor.getInt(cursor.getColumnIndexOrThrow(COL_LP_COMPLETED)));
            arr.put(obj);
        }
        cursor.close();
        return arr;
    }

    private JSONArray snapshotQuizResults(SQLiteDatabase db) throws Exception {
        JSONArray arr = new JSONArray();
        Cursor cursor = db.query(TABLE_QUIZ_RESULTS, null, COL_QR_USER_ID + "=?", new String[]{"1"}, null, null, null);
        while (cursor.moveToNext()) {
            JSONObject obj = new JSONObject();
            obj.put("country_id", cursor.getInt(cursor.getColumnIndexOrThrow(COL_QR_COUNTRY_ID)));
            obj.put("score", cursor.getInt(cursor.getColumnIndexOrThrow(COL_QR_SCORE)));
            obj.put("passed", cursor.getInt(cursor.getColumnIndexOrThrow(COL_QR_PASSED)));
            arr.put(obj);
        }
        cursor.close();
        return arr;
    }

    private void applyStats(SQLiteDatabase db, JSONObject stats) throws Exception {
        ContentValues values = new ContentValues();
        values.put(COL_TOTAL_XP, stats.optInt("total_xp", 0));
        values.put(COL_CURRENT_STREAK, stats.optInt("current_streak", 0));
        values.put(COL_LONGEST_STREAK, stats.optInt("longest_streak", 0));
        if (stats.has("last_login") && !stats.isNull("last_login")) {
            values.put(COL_LAST_LOGIN, stats.optString("last_login", null));
        } else {
            values.putNull(COL_LAST_LOGIN);
        }
        db.update(TABLE_USER_STATS, values, COL_USER_ID + "=?", new String[]{"1"});
    }

    private void applyPreferences(SQLiteDatabase db, JSONArray prefs) throws Exception {
        for (int i = 0; i < prefs.length(); i++) {
            JSONObject obj = prefs.getJSONObject(i);
            ContentValues values = new ContentValues();
            values.put(COL_PREF_KEY, obj.optString("key"));
            values.put(COL_PREF_VALUE, obj.optString("value", null));
            db.insertWithOnConflict(TABLE_USER_PREFS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    private void applyUserProgress(SQLiteDatabase db, JSONArray countries) throws Exception {
        for (int i = 0; i < countries.length(); i++) {
            JSONObject obj = countries.getJSONObject(i);
            ContentValues values = new ContentValues();
            values.put(COL_USER_ID, 1);
            values.put(COL_COUNTRY_ID, obj.optInt("country_id"));
            values.put(COL_LESSONS_COMPLETED, obj.optInt("lessons_completed", 0));
            values.put(COL_QUIZZES_COMPLETED, obj.optInt("quizzes_completed", 0));
            values.put(COL_IS_UNLOCKED, obj.optInt("is_unlocked", 0));
            db.insertWithOnConflict(TABLE_USER_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    private void applyLessonProgress(SQLiteDatabase db, JSONArray lessons) throws Exception {
        for (int i = 0; i < lessons.length(); i++) {
            JSONObject obj = lessons.getJSONObject(i);
            ContentValues values = new ContentValues();
            values.put(COL_LP_USER_ID, 1);
            values.put(COL_LP_LESSON_ID, obj.optInt("lesson_id"));
            values.put(COL_LP_COMPLETED, obj.optInt("completed", 0));
            db.insertWithOnConflict(TABLE_LESSON_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    private void applyQuizResults(SQLiteDatabase db, JSONArray quizzes) throws Exception {
        for (int i = 0; i < quizzes.length(); i++) {
            JSONObject obj = quizzes.getJSONObject(i);
            ContentValues values = new ContentValues();
            values.put(COL_QR_USER_ID, 1);
            values.put(COL_QR_COUNTRY_ID, obj.optInt("country_id"));
            values.put(COL_QR_SCORE, obj.optInt("score", 0));
            values.put(COL_QR_PASSED, obj.optInt("passed", 0));
            db.insertWithOnConflict(TABLE_QUIZ_RESULTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    private void ensureMalaysiaUnlocked(SQLiteDatabase db) {
        ContentValues progress = new ContentValues();
        progress.put(COL_USER_ID, 1);
        progress.put(COL_COUNTRY_ID, 1);
        progress.put(COL_IS_UNLOCKED, 1);
        db.insertWithOnConflict(TABLE_USER_PROGRESS, null, progress, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private String readFile(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[(int) file.length()];
            int read = fis.read(buffer);
            if (read <= 0) return "";
            return new String(buffer, 0, read, StandardCharsets.UTF_8);
        }
    }

    private void writeFile(File file, String data) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data.getBytes(StandardCharsets.UTF_8));
        }
    }

    // Data Models
    public static class Country {
        public int id;
        public String name;
        public String region;
        public double latitude;
        public double longitude;
        public int totalLessons;
        public int totalQuizzes;
        public boolean isUnlocked;
    }

    public static class Lesson {
        public int id;
        public int countryId;
        public String title;
        public String content;
        public int order;
        public int xpReward;
        public boolean isCompleted;
        public boolean isUnlocked;
    }

    public static class QuizQuestion {
        public int id;
        public int countryId;
        public String question;
        public String optionA;
        public String optionB;
        public String optionC;
        public String optionD;
        public int correctOption; // 1-4
    }

    public static class CultureFact {
        public int id;
        public int countryId;
        public String countryName;
        public String title;
        public String content;
    }
}
