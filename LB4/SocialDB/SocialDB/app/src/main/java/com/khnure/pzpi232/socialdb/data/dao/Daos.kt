package com.khnure.pzpi232.socialdb.data.dao

import androidx.room.*
import com.khnure.pzpi232.socialdb.data.entities.*
import com.khnure.pzpi232.socialdb.data.relations.*
import kotlinx.coroutines.flow.Flow

// ─────────────────────────────────────────────
// USER DAO
// ─────────────────────────────────────────────
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: User): Long

    @Update
    suspend fun update(user: User)

    @Delete
    suspend fun delete(user: User)

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): User?

    @Query("SELECT * FROM users ORDER BY created_at DESC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE username LIKE '%' || :q || '%' OR full_name LIKE '%' || :q || '%'")
    fun searchUsers(q: String): Flow<List<User>>

    @Transaction
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserWithPosts(userId: Long): UserWithPosts?

    @Transaction
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserWithFriends(userId: Long): UserWithFriends?
}

// ─────────────────────────────────────────────
// FRIEND DAO
// ─────────────────────────────────────────────
@Dao
interface FriendDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(friend: Friend)

    @Delete
    suspend fun delete(friend: Friend)

    @Query("UPDATE friends SET status = :status WHERE user_id = :userId AND friend_id = :friendId")
    suspend fun updateStatus(userId: Long, friendId: Long, status: FriendStatus)

    @Query("SELECT * FROM friends WHERE user_id = :userId AND status = :status")
    fun getFriends(userId: Long, status: FriendStatus = FriendStatus.ACCEPTED): Flow<List<Friend>>

    @Query("SELECT COUNT(*) FROM friends WHERE user_id = :userId AND status = 'ACCEPTED'")
    suspend fun getFriendCount(userId: Long): Int

    @Query("SELECT * FROM friends WHERE user_id = :userId AND friend_id = :friendId LIMIT 1")
    suspend fun getFriendship(userId: Long, friendId: Long): Friend?
}

// ─────────────────────────────────────────────
// POST DAO
// ─────────────────────────────────────────────
@Dao
interface PostDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(post: Post): Long

    @Update
    suspend fun update(post: Post)

    @Delete
    suspend fun delete(post: Post)

    // Всі пости, найновіші першими
    @Transaction
    @Query("SELECT * FROM posts ORDER BY created_at DESC")
    fun getAllPosts(): Flow<List<PostWithAuthor>>

    // Пости конкретного користувача
    @Transaction
    @Query("SELECT * FROM posts WHERE author_id = :userId ORDER BY created_at DESC")
    fun getPostsByUser(userId: Long): Flow<List<PostWithAuthor>>

    // Пошук за змістом
    @Transaction
    @Query("SELECT * FROM posts WHERE content LIKE '%' || :query || '%' ORDER BY created_at DESC")
    fun searchByContent(query: String): Flow<List<PostWithAuthor>>

    // Фільтр за тегом
    @Transaction
    @Query("SELECT * FROM posts WHERE tags LIKE '%' || :tag || '%' ORDER BY created_at DESC")
    fun filterByTag(tag: String): Flow<List<PostWithAuthor>>

    // Фільтр за автором (ім'я або username)
    @Transaction
    @Query("""
        SELECT p.* FROM posts p
        INNER JOIN users u ON p.author_id = u.id
        WHERE u.username LIKE '%' || :author || '%'
           OR u.full_name LIKE '%' || :author || '%'
        ORDER BY p.created_at DESC
    """)
    fun filterByAuthor(author: String): Flow<List<PostWithAuthor>>

    // Пости за діапазоном дат
    @Transaction
    @Query("SELECT * FROM posts WHERE created_at BETWEEN :from AND :to ORDER BY created_at DESC")
    fun filterByDate(from: Long, to: Long): Flow<List<PostWithAuthor>>

    // Комбінований пошук
    @Transaction
    @Query("""
        SELECT p.* FROM posts p
        INNER JOIN users u ON p.author_id = u.id
        WHERE (:query = '' OR p.content LIKE '%' || :query || '%')
          AND (:tag   = '' OR p.tags    LIKE '%' || :tag   || '%')
          AND (:author= '' OR u.username LIKE '%' || :author || '%'
                          OR u.full_name LIKE '%' || :author || '%')
        ORDER BY p.created_at DESC
    """)
    fun search(query: String, tag: String, author: String): Flow<List<PostWithAuthor>>

    // Повна інформація про пост
    @Transaction
    @Query("SELECT * FROM posts WHERE id = :postId")
    suspend fun getPostFull(postId: Long): PostFull?

    // Топ постів за кількістю лайків
    @Transaction
    @Query("""
        SELECT p.* FROM posts p
        LEFT JOIN likes l ON p.id = l.post_id
        GROUP BY p.id
        ORDER BY COUNT(l.user_id) DESC
        LIMIT :limit
    """)
    fun getTopPosts(limit: Int = 20): Flow<List<PostWithAuthor>>
}

// ─────────────────────────────────────────────
// COMMENT DAO
// ─────────────────────────────────────────────
@Dao
interface CommentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(comment: Comment): Long

    @Update
    suspend fun update(comment: Comment)

    @Delete
    suspend fun delete(comment: Comment)

    // Всі коментарі до поста
    @Transaction
    @Query("SELECT * FROM comments WHERE post_id = :postId AND parent_id IS NULL ORDER BY created_at ASC")
    fun getRootComments(postId: Long): Flow<List<CommentWithAuthor>>

    // Відповіді на коментар
    @Transaction
    @Query("SELECT * FROM comments WHERE parent_id = :parentId ORDER BY created_at ASC")
    fun getReplies(parentId: Long): Flow<List<CommentWithAuthor>>

    // Кількість коментарів до поста
    @Query("SELECT COUNT(*) FROM comments WHERE post_id = :postId")
    suspend fun getCommentCount(postId: Long): Int

    // Всі коментарі користувача
    @Transaction
    @Query("SELECT * FROM comments WHERE author_id = :userId ORDER BY created_at DESC")
    fun getCommentsByUser(userId: Long): Flow<List<CommentWithAuthor>>
}

// ─────────────────────────────────────────────
// LIKE DAO
// ─────────────────────────────────────────────
@Dao
interface LikeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun like(like: Like)

    @Delete
    suspend fun unlike(like: Like)

    @Query("SELECT COUNT(*) FROM likes WHERE post_id = :postId")
    suspend fun getLikeCount(postId: Long): Int

    @Query("SELECT COUNT(*) FROM likes WHERE post_id = :postId AND user_id = :userId")
    suspend fun isLiked(postId: Long, userId: Long): Int

    @Query("SELECT * FROM likes WHERE post_id = :postId")
    fun getLikesForPost(postId: Long): Flow<List<Like>>

    // Пости, які лайкнув користувач
    @Transaction
    @Query("""
        SELECT p.* FROM posts p
        INNER JOIN likes l ON p.id = l.post_id
        WHERE l.user_id = :userId
        ORDER BY l.created_at DESC
    """)
    fun getLikedPostsByUser(userId: Long): Flow<List<PostWithAuthor>>
}
