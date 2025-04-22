import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nmj_enterprise.crm_lite.utils.ValidationUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidationUtilsTest {

    private lateinit var realContext: Context

    @Before
    fun setUp() {
        realContext = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun validateNameReturnsTrueForValidName() {
        assertTrue(ValidationUtils.validateName(realContext, "Valid Name"))
    }

    @Test
    fun validateNameReturnsFalseForEmptyName() {
        assertFalse(ValidationUtils.validateName(realContext, ""))
    }

    @Test
    fun validatePhoneReturnsTrueForValidPhone() {
        assertTrue(ValidationUtils.validatePhone(realContext, "1234567890"))
    }

    @Test
    fun validatePhoneReturnsFalseForInvalidPhone() {
        assertFalse(ValidationUtils.validatePhone(realContext, "123abc"))
    }

    @Test
    fun validateEmailReturnsTrueForValidEmail() {
        assertTrue(ValidationUtils.validateEmail(realContext, "test@example.com"))
    }

    @Test
    fun validateEmailReturnsFalseForInvalidEmail() {
        assertFalse(ValidationUtils.validateEmail(realContext, "invalid-email"))
    }
}