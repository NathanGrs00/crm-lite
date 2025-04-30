package com.nmj_enterprise.crm_lite.model

// Klasse om gegevens van een klant te representeren.
class Customer (var id : String = "", // Unieke identificatie. (Firebase maakt een String aan, geen Int als ID)
                val userId: String = "", // Gebruikers id, om ervoor te zorgen dat de klant niet globaal is, maar van een gebruiker.
                var fullName: String = "",
                var email: String = "",
                var phone: String = "", // Contactgegevens
                var street: String = "",
                var houseNumber: String = "",
                var place: String = "",
                var postalCode: String = "",
                var country: String = "",
                var kvkNumber: String? = "", // Optionele kvk-nummer optie (voor bedrijfsmatige klanten)
                var paymentMethod: String = "", // Betalingsmanier (Requirement van opdrachtgever)
                var notes: String = "",
                var logoUrl: String = ""){   //Notities opgeslagen in een string.

    override fun toString(): String {
        return "Customer(id='$id', userId='$userId', fullName='$fullName', email='$email', phone='$phone', street='$street', houseNumber='$houseNumber', place='$place', postalCode='$postalCode', country='$country', kvkNumber=$kvkNumber, paymentMethod='$paymentMethod', notes='$notes', logoUrl='$logoUrl')"
    }

}
