package cn.mindsoul.pico.aquarium
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import kotlinx.coroutines.runBlocking
import cn.mindsoul.pico.aquarium.ui.account.AccountViewModel
@RunWith(AndroidJUnit4::class)
class LocalAccountTest {
 @Test fun registrationPersistsAndRejectsIncorrectCredentials()=runBlocking {
 val context=InstrumentationRegistry.getInstrumentation().targetContext
 val email="test-${System.nanoTime()}@example.invalid"
 val key=android.util.Base64.encodeToString(email.toByteArray(),android.util.Base64.NO_WRAP)
 val prefs=context.getSharedPreferences("local_accounts",0)
 try {
 val first=AccountViewModel(context)
 assertTrue(first.submit(email,"short","short",true).isNotEmpty())
 assertTrue(first.submit(email,"test-only-123","different",true).isNotEmpty())
 val issued=first.requestCode(email,true)
 val code=Regex("[0-9]{6}").find(issued)!!.value
 assertEquals("",first.submit(email,"test-only-123","test-only-123",true,code))
 assertEquals(email,first.user.value)
 assertFalse(prefs.getString(key,"")!!.contains("test-only-123"))
 val second=AccountViewModel(context)
 assertTrue(second.submit(email,"test-only-123","test-only-123",true).isNotEmpty())
 assertTrue(second.submit(email,"wrong-password","",false).isNotEmpty())
 assertNull(second.user.value)
 assertEquals("",second.submit(email.uppercase(),"test-only-123","",false))
 assertEquals(email,second.user.value)
 val third=AccountViewModel(context)
 val loginCode=Regex("[0-9]{6}").find(third.requestCode(email,false))!!.value
 assertEquals("",third.loginWithCode(email,loginCode))
 assertTrue(third.loginWithCode(email,loginCode).isNotEmpty())
 }finally{prefs.edit().remove(key).commit()}
 }
}
