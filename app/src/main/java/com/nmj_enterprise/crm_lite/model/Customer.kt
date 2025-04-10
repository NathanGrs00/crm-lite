package com.nmj_enterprise.crm_lite.model

// Klasse om gegevens van een klant te representeren.
class Customer (val id : String, // Unieke identificatie. (Firebase maakt een String aan, geen Int als ID)
                val userId: String, // Gebruikers id, om ervoor te zorgen dat de klant niet globaal is, maar van een gebruiker.
                val fullName: String,
                val email: String,
                val phone: String, // Contactgegevens
                val street: String,
                val houseNumber: String,
                val place: String,
                val postalCode: String,
                val country: String,
                val kvkNumber: String?, // Optionele kvk-nummer optie (voor bedrijfsmatige klanten)
                val paymentMethod: String, // Betalingsmanier (Requirement van opdrachtgever)
                val notes: String,
                val logoUrl: String){   //Notities opgeslagen in een string.

    override fun toString(): String {
        return "Customer(id='$id', userId='$userId', fullName='$fullName', email='$email', phone='$phone', street='$street', houseNumber='$houseNumber', place='$place', postalCode='$postalCode', country='$country', kvkNumber=$kvkNumber, paymentMethod='$paymentMethod', notes='$notes', logoUrl='$logoUrl')"
    }

}
