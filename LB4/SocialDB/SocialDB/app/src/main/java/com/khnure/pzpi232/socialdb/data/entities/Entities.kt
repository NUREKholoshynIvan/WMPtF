package com.khnure.pzpi232.socialdb.data.entities

import androidx.room.*

// ─────────────────────────────────────────────
// КОРИСТУВАЧІ
// ─────────────────────────────────────────────
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true),
               Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "username")   val username: String,
    @ColumnInfo(name = "email")      val email: String,
    @ColumnInfo(name = "full_name")  val fullName: String,
    @ColumnInfo(name = "bio")        val bio: String = "",
    @ColumnInfo(name = "avatar_url") val avatarUrl: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
// ДРУЗІ
// Зв'язок багато-до-багато між користувачами.
// Обмеження: userId != friendId; пара унікальна.
// ─────────────────────────────────────────────
@Entity(
    tableName = "friends",
    primaryKeys = ["user_id", "friend_id"],
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["friend_id"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("user_id"), Index("friend_id")]
)
data class Friend(
    @ColumnInfo(name = "user_id")   val userId: Long,
    @ColumnInfo(name = "friend_id") val friendId: Long,
    @ColumnInfo(name = "status")    val status: FriendStatus = FriendStatus.PENDING,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

enum class FriendStatus { PENDING, ACCEPTED, BLOCKED }

// ─────────────────────────────────────────────
// ПОСТИ
// Зовнішній ключ на Users (CASCADE DELETE).
// ─────────────────────────────────────────────
@Entity(
    tableName = "posts",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["author_id"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("author_id")]
)
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "author_id")  val authorId: Long,
    @ColumnInfo(name = "content")    val content: String,
    @ColumnInfo(name = "image_url")  val imageUrl: String = "",
    @ColumnInfo(name = "tags")       val tags: String = "",   // "kotlin,android,dev"
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
// КОМЕНТАРІ
// Зовнішні ключі на Users та Posts.
// Підтримка відповідей (parentId → рекурсивний зв'язок).
// ─────────────────────────────────────────────
@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["author_id"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Post::class, parentColumns = ["id"], childColumns = ["post_id"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("author_id"), Index("post_id"), Index("parent_id")]
)
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "post_id")    val postId: Long,
    @ColumnInfo(name = "author_id")  val authorId: Long,
    @ColumnInfo(name = "content")    val content: String,
    @ColumnInfo(name = "parent_id")  val parentId: Long? = null,  // null = кореневий коментар
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────
// ЛАЙКИ
// Складений первинний ключ userId+postId — лайк унікальний.
// ─────────────────────────────────────────────
@Entity(
    tableName = "likes",
    primaryKeys = ["user_id", "post_id"],
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Post::class, parentColumns = ["id"], childColumns = ["post_id"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("user_id"), Index("post_id")]
)
data class Like(
    @ColumnInfo(name = "user_id")    val userId: Long,
    @ColumnInfo(name = "post_id")    val postId: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
