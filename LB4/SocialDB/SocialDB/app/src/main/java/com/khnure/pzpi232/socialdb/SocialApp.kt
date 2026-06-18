package com.khnure.pzpi232.socialdb

import android.app.Application
import com.khnure.pzpi232.socialdb.data.SocialDatabase
import com.khnure.pzpi232.socialdb.repository.SocialRepository

class SocialApp : Application() {
    val db by lazy { SocialDatabase.getInstance(this) }
    val repository by lazy { SocialRepository(db) }
}
