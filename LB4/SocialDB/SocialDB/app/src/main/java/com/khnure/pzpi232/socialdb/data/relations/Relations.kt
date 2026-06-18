package com.khnure.pzpi232.socialdb.data.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.khnure.pzpi232.socialdb.data.entities.*

// Пост разом з автором
data class PostWithAuthor(
    @Embedded val post: Post,
    @Relation(parentColumn = "author_id", entityColumn = "id")
    val author: User
)

// Коментар разом з автором
data class CommentWithAuthor(
    @Embedded val comment: Comment,
    @Relation(parentColumn = "author_id", entityColumn = "id")
    val author: User
)

// Пост з автором, кількістю лайків та коментарів (через DTO)
data class PostFull(
    @Embedded val post: Post,
    @Relation(parentColumn = "author_id", entityColumn = "id")
    val author: User,
    @Relation(parentColumn = "id", entityColumn = "post_id")
    val comments: List<Comment>,
    @Relation(parentColumn = "id", entityColumn = "post_id")
    val likes: List<Like>
)

// Всі пости користувача
data class UserWithPosts(
    @Embedded val user: User,
    @Relation(parentColumn = "id", entityColumn = "author_id")
    val posts: List<Post>
)

// Друзі користувача
data class UserWithFriends(
    @Embedded val user: User,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = Friend::class,
            parentColumn = "user_id",
            entityColumn = "friend_id"
        )
    )
    val friends: List<User>
)
