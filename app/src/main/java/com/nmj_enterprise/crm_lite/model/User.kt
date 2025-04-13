package com.nmj_enterprise.crm_lite.model

// Klasse die de gegevens van een gebruiker representeert
class User(val id: String = "",
           val adminId: String = "", // Om een gebruiker te koppelen aan) een super-admin account{
           val companyName: String = "",
           val email: String = "",
           val password: String = "", // (mogelijk later nog hashen)
           val phone: String = "",
           val website: String = "",
           val street: String = "",
           val houseNumber: String = "",
           val place: String = "",
           val postalCode: String = "",
           val country: String = "",
           val kvkNumber: String = "",
           val btwNumber: String = "", // (belastingsnummer)
           val ibanNumber: String = "",
           val licenseKey: String = "",
           val logoUrl: String = "") {




    override fun toString(): String {
        return "User(id='$id', adminId='$adminId', companyName='$companyName', email='$email', password='$password', phone='$phone', website='$website', street='$street', houseNumber='$houseNumber', place='$place', postalCode='$postalCode', country='$country', kvkNumber='$kvkNumber', btwNumber='$btwNumber', ibanNumber='$ibanNumber', licenseKey=$licenseKey, logoUrl='$logoUrl')"
    }

}