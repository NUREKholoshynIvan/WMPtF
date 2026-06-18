package com.khnure.pzpi232.socialdb.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.khnure.pzpi232.socialdb.data.dao.*
import com.khnure.pzpi232.socialdb.data.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, Friend::class, Post::class, Comment::class, Like::class],
    version = 1,
    exportSchema = false
)
abstract class SocialDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun friendDao(): FriendDao
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
    abstract fun likeDao(): LikeDao

    companion object {
        @Volatile private var INSTANCE: SocialDatabase? = null

        fun getInstance(context: Context): SocialDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, SocialDatabase::class.java, "social_db")
                    .addCallback(SeedCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }

    // Наповнення тестовими даними при першому запуску
    private class SeedCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch { seedData(database) }
            }
        }

        private suspend fun seedData(db: SocialDatabase) {
            val userDao = db.userDao()
            val postDao = db.postDao()
            val commentDao = db.commentDao()
            val likeDao = db.likeDao()
            val friendDao = db.friendDao()

            // Користувачі
            val u1 = userDao.insert(User(username = "ivan_kh", email = "ivan@khnure.ua", fullName = "Холошин Іван", bio = "ПЗПІ-23-2, ХНУРЕ"))
            val u2 = userDao.insert(User(username = "olena_d", email = "olena@khnure.ua", fullName = "Оленa Дем'яненко", bio = "Студентка ХНУРЕ"))
            val u3 = userDao.insert(User(username = "mykola_s", email = "mykola@khnure.ua", fullName = "Микола Савченко", bio = "Android розробник"))

            // Дружба
            friendDao.insert(Friend(userId = u1, friendId = u2, status = FriendStatus.ACCEPTED))
            friendDao.insert(Friend(userId = u2, friendId = u1, status = FriendStatus.ACCEPTED))
            friendDao.insert(Friend(userId = u1, friendId = u3, status = FriendStatus.PENDING))

            // Пости
            val p1 = postDao.insert(Post(authorId = u1, content = "Перший пост у соцмережі! Kotlin + Room 🚀", tags = "kotlin,android,room"))
            val p2 = postDao.insert(Post(authorId = u2, content = "Вивчаю Android розробку. Дуже цікаво!", tags = "android,навчання"))
            val p3 = postDao.insert(Post(authorId = u3, content = "Room Database — найкращий спосіб зберігати дані локально.", tags = "kotlin,room,database"))
            val p4 = postDao.insert(Post(authorId = u1, content = "Kotlin Coroutines спрощують асинхронне програмування.", tags = "kotlin,coroutines"))

            // Коментарі
            val c1 = commentDao.insert(Comment(postId = p1, authorId = u2, content = "Вітаю! Чудовий старт 🎉"))
            val c2 = commentDao.insert(Comment(postId = p1, authorId = u3, content = "Погоджуюсь, Kotlin крутий!"))
            commentDao.insert(Comment(postId = p1, authorId = u1, content = "Дякую всім!", parentId = c1))
            commentDao.insert(Comment(postId = p2, authorId = u1, content = "Тримайся, все вийде!"))
            commentDao.insert(Comment(postId = p3, authorId = u2, content = "Абсолютно згодна!"))

            // Лайки
            likeDao.like(Like(userId = u2, postId = p1))
            likeDao.like(Like(userId = u3, postId = p1))
            likeDao.like(Like(userId = u1, postId = p2))
            likeDao.like(Like(userId = u1, postId = p3))
            likeDao.like(Like(userId = u2, postId = p3))
            likeDao.like(Like(userId = u3, postId = p4))
        }
    }
}
