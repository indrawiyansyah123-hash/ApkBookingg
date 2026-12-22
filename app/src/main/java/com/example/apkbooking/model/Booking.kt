package com.example.apkbooking.model

data class Booking (
    var bId : Int? = null,
    var mId: Int? = null,
    var aId: Int? = null,
    var aTable: String? = null,
    var mName: String? = null,
    var bTimeBooking: String? = null,
    var bPrice: Int? = null,
    var bDuration: Int? = null,
    var bStatus: String? = null
)