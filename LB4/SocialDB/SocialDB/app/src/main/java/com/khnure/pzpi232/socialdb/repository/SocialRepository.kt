package com.khnure.pzpi232.socialdb.repository

import com.khnure.pzpi232.socialdb.data.SocialDatabase
import com.khnure.pzpi232.socialdb.data.entities.*
import com.khnure.pzpi232.socialdb.data.relations.*
import kotlinx.coroutines.flow.Flow

class SocialRepository(private val db: SocialDatabase) {

    // ─── Users ───────────────────────────────
    suspend fun createUser(username: String, email: String, fullName: String, bio: String = ""): Long =
        db.userDao().insert(User(username = username, email = email, fullName = fullName, bio = bio))

    suspend fun updateUser(user: User) = db.userDao().update(user)

    suspend fun getUserById(id: Long): User? = db.userDao().getById(id)

    fun getAllUsers(): Flow<List<User>> = db.userDao().getAllUsers()

    fun searchUsers(query: String): Flow<List<User>> = db.userDao().searchUsers(query)

    suspend fun getUserWithPosts(userId: Long): UserWithPosts? = db.userDao().getUserWithPosts(userId)

    // ─── Friends ─────────────────────────────
    suspend fun sendFriendRequest(fromId: Long, toId: Long) {
        db.friendDao().insert(Friend(userId = fromId, friendId = toId))
    }

    suspend fun acceptFriendRequest(fromId: Long, toId: Long) {
        db.friendDao().updateStatus(fromId, toId, FriendStatus.ACCEPTED)
        // Додаємо зворотній зв'язок
        db.friendDao().insert(Friend(userId = toId, friendId = fromId, status = FriendStatus.ACCEPTED))
    }

    suspend fun removeFriend(userId: Long, friendId: Long) {
        db.friendDao().delete(Friend(userId = userId, friendId = friendId))
        db.friendDao().delete(Friend(userId = friendId, friendId = userId))
    }

    fun getFriends(userId: Long): Flow<List<Friend>> = db.friendDao().getFriends(userId)

    suspend fun getFriendCount(userId: Long): Int = db.friendDao().getFriendCount(userId)

    // ─── Posts ───────────────────────────────
    suspend fun createPost(authorId: Long, content: String, tags: String = "", imageUrl: String = ""): Long =
        db.postDao().insert(Post(authorId = authorId, content = content, tags = tags, imageUrl = imageUrl))

    suspend fun updatePost(post: Post) = db.postDao().update(post.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deletePost(post: Post) = db.postDao().delete(post)

    fun getAllPosts(): Flow<List<PostWithAuthor>> = db.postDao().getAllPosts()

    fun getPostsByUser(userId: Long): Flow<List<PostWithAuthor>> = db.postDao().getPostsByUser(userId)

    fun getTopPosts(limit: Int = 20): Flow<List<PostWithAuthor>> = db.postDao().getTopPosts(limit)

    suspend fun getPostFull(postId: Long): PostFull? = db.postDao().getPostFull(postId)

    // ─── Posts Search & Filter ────────────────
    fun searchPosts(query: String = "", tag: String = "", author: String = ""): Flow<List<PostWithAuthor>> =
        db.postDao().search(query, tag, author)

    fun filterByTag(tag: String): Flow<List<PostWithAuthor>> = db.postDao().filterByTag(tag)

    fun filterByAuthor(author: String): Flow<List<PostWithAuthor>> = db.postDao().filterByAuthor(author)

    fun filterByDate(from: Long, to: Long): Flow<List<PostWithAuthor>> = db.postDao().filterByDate(from, to)

    // ─── Comments ────────────────────────────
    suspend fun addComment(postId: Long, authorId: Long, content: String, parentId: Long? = null): Long =
        db.commentDao().insert(Comment(postId = postId, authorId = authorId, content = content, parentId = parentId))

    suspend fun deleteComment(comment: Comment) = db.commentDao().delete(comment)

    fun getComments(postId: Long): Flow<List<CommentWithAuthor>> = db.commentDao().getRootComments(postId)

    fun getReplies(parentId: Long): Flow<List<CommentWithAuthor>> = db.commentDao().getReplies(parentId)

    suspend fun getCommentCount(postId: Long): Int = db.commentDao().getCommentCount(postId)

    // ─── Likes ───────────────────────────────
    suspend fun toggleLike(userId: Long, postId: Long): Boolean {
        val isLiked = db.likeDao().isLiked(postId, userId) > 0
        return if (isLiked) {
            db.likeDao().unlike(Like(userId = userId, postId = postId))
            false
        } else {
            db.likeDao().like(Like(userId = userId, postId = postId))
            true
        }
    }

    suspend fun getLikeCount(postId: Long): Int = db.likeDao().getLikeCount(postId)

    suspend fun isLiked(postId: Long, userId: Long): Boolean = db.likeDao().isLiked(postId, userId) > 0

    fun getLikedPostsByUser(userId: Long): Flow<List<PostWithAuthor>> = db.likeDao().getLikedPostsByUser(userId)
}
