package com.example.LocationTracker

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class User : RealmObject {
    var id : ObjectId = ObjectId()
    @PrimaryKey
    var email: String = ""
    var name: String = ""
    var password: String = ""
}