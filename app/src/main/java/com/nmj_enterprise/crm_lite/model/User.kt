package com.nmj_enterprise.crm_lite.model

// Klasse die de gegevens van een gebruiker representeert
class User(var id: String = "",
           var adminId: String = "", // Om een gebruiker te koppelen aan) een super-admin account{
           var companyName: String = "",
           var email: String = "",
           var password: String = "", // (mogelijk later nog hashen)
           var phone: String = "",
           var website: String = "",
           var street: String = "",
           var houseNumber: String = "",
           var place: String = "",
           var postalCode: String = "",
           var country: String = "",
           var kvkNumber: String = "",
           var btwNumber: String = "", // (belastingsnummer)
           var ibanNumber: String = "",
           var licenseKey: String = "",
           var logoUrl: String = "") {

    override fun toString(): String {
        return "User(id='$id', adminId='$adminId', companyName='$companyName', email='$email', password='$password', phone='$phone', website='$website', street='$street', houseNumber='$houseNumber', place='$place', postalCode='$postalCode', country='$country', kvkNumber='$kvkNumber', btwNumber='$btwNumber', ibanNumber='$ibanNumber', licenseKey=$licenseKey, logoUrl='$logoUrl')"
    }

}