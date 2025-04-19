package com.nmj_enterprise.crm_lite.model

import android.os.Parcel
import android.os.Parcelable

// Klasse die gegevens van een product representeert en Parcelable implementeert
class Product(
    val id: String = "",
    val userId: String = "",
    var name: String = "",
    var description: String = "",
    var price: Double = 0.0,
    val tax: Double = 0.0
) : Parcelable {

    // Constructor die de gegevens leest uit een Parcel
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readDouble(),
        parcel.readDouble()
    )

    // Methode om de objecteigenschappen naar een Parcel te schrijven
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(userId)
        parcel.writeString(name)
        parcel.writeString(description)
        parcel.writeDouble(price)
        parcel.writeDouble(tax)
    }

    // Beschrijft de inhoud van het object, meestal 0
    override fun describeContents(): Int {
        return 0
    }

    // CREATOR object om de klasse uit een Parcel te kunnen maken
    companion object CREATOR : Parcelable.Creator<Product> {
        override fun createFromParcel(parcel: Parcel): Product {
            return Product(parcel)
        }

        override fun newArray(size: Int): Array<Product?> {
            return arrayOfNulls(size)
        }
    }

    override fun toString(): String {
        return "Product(id='$id', userId='$userId', name='$name', description='$description', price=$price, tax=$tax)"
    }
}
