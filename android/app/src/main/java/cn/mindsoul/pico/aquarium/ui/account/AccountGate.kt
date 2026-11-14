package cn.mindsoul.pico.aquarium.ui.account
import android.content.Context
import cn.mindsoul.pico.aquarium.domain.model.LocalVerification
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.saveable.rememberSaveable
import com.pico.spatial.ui.design.windows.AlertDialog
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.aquarium.R
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.security.SecureRandom
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AccountViewModel(context:Context):ViewModel(){
 private val prefs=context.applicationContext.getSharedPreferences("local_accounts",Context.MODE_PRIVATE)
 val user=MutableStateFlow<String?>(null)
 fun enterGuest(){user.value="guest"}
 private val verification=LocalVerification()
 fun requestCode(email:String,register:Boolean):String {
 val id=email.trim().lowercase()
 if(!android.util.Patterns.EMAIL_ADDRESS.matcher(id).matches())return "请输入有效邮箱"
 return verification.issue(id,if(register)"register"else"login")
 }
 fun loginWithCode(email:String,code:String):String {
 val id=email.trim().lowercase()
 if(!android.util.Patterns.EMAIL_ADDRESS.matcher(id).matches())return "请输入有效邮箱"
 val key=Base64.encodeToString(id.toByteArray(),Base64.NO_WRAP)
 if(!prefs.contains(key))return "本机尚无该账号，请先注册"
 val error=verification.verify(id,"login",code)
 if(error.isNotEmpty())return error
 user.value=id;return ""
 }
 suspend fun submit(email:String,password:String,confirm:String,register:Boolean,code:String=""):String=withContext(Dispatchers.Default){
 val id=email.trim().lowercase()
 if(!android.util.Patterns.EMAIL_ADDRESS.matcher(id).matches())return@withContext "请输入有效邮箱"
 if(password.length<8)return@withContext "密码至少8位"
 if(register&&password!=confirm)return@withContext "两次密码不一致"
 val key=Base64.encodeToString(id.toByteArray(),Base64.NO_WRAP)
 fun hash(salt:ByteArray):ByteArray {val spec=PBEKeySpec(password.toCharArray(),salt,120000,256);return try{SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded}finally{spec.clearPassword()}}
 if(register){
 if(prefs.contains(key))return@withContext "该邮箱已注册，请登录"
 val error=verification.verify(id,"register",code)
 if(error.isNotEmpty())return@withContext error
 val salt=ByteArray(16).also{SecureRandom().nextBytes(it)}
 if(!prefs.edit().putString(key,Base64.encodeToString(salt,Base64.NO_WRAP)+":"+Base64.encodeToString(hash(salt),Base64.NO_WRAP)).commit())return@withContext "本机存储失败，请重试"
 }else{
 val saved=prefs.getString(key,null)?.split(":")?:return@withContext "账号或密码不正确"
 if(!MessageDigest.isEqual(hash(Base64.decode(saved[0],Base64.NO_WRAP)),Base64.decode(saved[1],Base64.NO_WRAP)))return@withContext "账号或密码不正确"
 }
 user.value=id;""
 }
}
@Composable fun rememberAccount():AccountViewModel {val context=LocalContext.current;return remember{AccountViewModel(context)}}
@Composable fun AccountGate(account:AccountViewModel){
 var splash by rememberSaveable{mutableStateOf(true)}
 var register by rememberSaveable{mutableStateOf(false)}
 var passwordLogin by rememberSaveable{mutableStateOf(false)}
 var policy by rememberSaveable{mutableStateOf<String?>(null)}
 var email by rememberSaveable{mutableStateOf("")}
 var code by remember{mutableStateOf("")};var codeHint by remember{mutableStateOf("")}
 var password by remember{mutableStateOf("")};var confirm by remember{mutableStateOf("")}
 var busy by remember{mutableStateOf(false)};var message by remember{mutableStateOf("")}
 val scope=rememberCoroutineScope()
 if(splash){
 Column(Modifier.fillMaxSize().padding(32.dp),verticalArrangement=Arrangement.SpaceBetween){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 Spacer(Modifier.weight(1f))
 GuestEntry(account::enterGuest)
 }
 Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp)){
 Image(painterResource(R.drawable.ic_aquarium_brand),"空间水族馆",Modifier.size(188.dp).clip(RoundedCornerShape(44.dp)))
 Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text("空间水族馆",style=PicoTheme.typography.headlineLarge,fontSize=40.sp,lineHeight=50.sp,fontWeight=FontWeight.Bold,color=PicoTheme.colorScheme.labelPrimary)
 Text("把海洋带到身边，与海洋一起慢慢呼吸",style=PicoTheme.typography.bodyLarge,fontSize=20.sp,lineHeight=30.sp,fontWeight=FontWeight.Normal,color=PicoTheme.colorScheme.labelSecondary,textAlign=TextAlign.Center)
 }
 }
 cn.mindsoul.pico.aquarium.ui.game.components.MindSoulSupport()
 Button(onClick={splash=false},modifier=Modifier.align(Alignment.CenterHorizontally).height(56.dp)){Text("开始陪伴 · 前往注册 / 登录",style=PicoTheme.typography.titleMedium)}
 }
 }else{
 Column(Modifier.fillMaxSize().padding(28.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(20.dp)){
 Image(painterResource(R.drawable.ic_aquarium_brand),"空间水族馆",Modifier.size(88.dp).clip(RoundedCornerShape(22.dp)))
 Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Text("空间水族馆",style=PicoTheme.typography.headlineLarge,fontSize=32.sp,lineHeight=40.sp,fontWeight=FontWeight.Bold)
 Text("把海洋带到身边，与海洋一起慢慢呼吸",style=PicoTheme.typography.bodyMedium,color=PicoTheme.colorScheme.labelSecondary)
 }
 GuestEntry(account::enterGuest,enabled=!busy)
 }
 Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(20.dp,Alignment.CenterVertically)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Text(if(register)"注册账号"else"登录 · 开始陪伴",modifier=Modifier.weight(1f),style=PicoTheme.typography.headlineSmall)
 if(!register)Button(enabled=!busy,onClick={passwordLogin=!passwordLogin;message="";password=""}){Text(if(passwordLogin)"使用邮箱验证码"else"使用密码登录")}
 }
 Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
 TextField(value=email,onValueChange={email=it;code="";codeHint="";message=""},placeholder={Text("邮箱")},singleLine=true,modifier=Modifier.fillMaxWidth().heightIn(min=60.dp),enabled=!busy)
 if(register||!passwordLogin){
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 TextField(value=code,onValueChange={code=it.filter{c->c in '0'..'9'}.take(6)},placeholder={Text("邮箱验证码（本机模拟）")},singleLine=true,modifier=Modifier.weight(1f).heightIn(min=60.dp),enabled=!busy)
 Button(enabled=!busy,onClick={codeHint=account.requestCode(email,register);message=""}){Text("获取验证码")}
 }
 if(codeHint.isNotEmpty())Text(codeHint,style=PicoTheme.typography.bodySmall)
 }
 if(register||passwordLogin)TextField(value=password,onValueChange={password=it},placeholder={Text(if(register)"设置密码（至少8位）"else"密码")},visualTransformation=PasswordVisualTransformation(),singleLine=true,modifier=Modifier.fillMaxWidth().heightIn(min=60.dp),enabled=!busy)
 if(register)TextField(value=confirm,onValueChange={confirm=it},placeholder={Text("再次输入密码")},visualTransformation=PasswordVisualTransformation(),singleLine=true,modifier=Modifier.fillMaxWidth().heightIn(min=60.dp),enabled=!busy)
 if(message.isNotEmpty())Text(message)
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Button(enabled=!busy,modifier=Modifier.height(56.dp),onClick={busy=true;scope.launch{try{
 message=if(!register&&!passwordLogin)account.loginWithCode(email,code)else account.submit(email,password,confirm,register,code)
 if(message.isEmpty()){password="";confirm="";code=""}
 }catch(e:CancellationException){throw e}catch(_:Exception){message="本机账号操作失败，请重试"}finally{busy=false}}}){Text(if(busy)"处理中…"else if(register)"完成注册并进入"else"登录并开始陪伴")}
 Button(enabled=!busy,onClick={register=!register;code="";codeHint="";message="";password="";confirm=""}){Text(if(register)"已有账号，去登录"else"没有账号，去注册")}
 }
 }
 }
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Button(enabled=!busy,onClick={splash=true}){Text("返回开屏")}
 Link(onClick={policy="terms"}){Text("用户协议",textDecoration=TextDecoration.Underline)}
 Link(onClick={policy="privacy"}){Text("隐私政策",textDecoration=TextDecoration.Underline)}
 }
 Text("本机测试版 · 验证码在本页显示，不发送邮件",style=PicoTheme.typography.bodySmall)
 cn.mindsoul.pico.aquarium.ui.game.components.MindSoulSupport()
 }
 }
 }
 policy?.let{kind->
 AlertDialog(onDismissRequest={policy=null},title={Text(if(kind=="privacy")"隐私政策 · 本机测试版"else"用户协议 · 本机测试版")},content={
 Column(verticalArrangement=Arrangement.spacedBy(16.dp)){
 Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 if(kind=="privacy"){
 Text("1. 游客模式：无需提供邮箱、密码，不创建本机账号。")
 Text("2. 本机账号：注册时保存邮箱、随机盐与密码摘要，用于本设备登录验证；不保存明文密码。账号功能不连接云端，不发送邮件。模拟验证码仅在本页显示，5分钟有效，使用后失效。")
 Text("3. 体验数据：海洋生物外观、互动与脑电演示在本机运行；脑电为模拟数据，不采集真实脑电。当前版本不提供跨设备同步。")
 Text("喜爱榜与心愿墙：选中品类的每日计数和你提交的留言保存在本设备，不上传服务器，不代表全体用户排行。清除应用数据或卸载将删除这些记录。")
 Text("照片与模型素材：仅访问你主动选择的文件或拍摄照片，保存到应用私有目录，不上传服务器。照片转3D服务尚未接入。清除应用数据或卸载将删除素材。")
 Text("4. 删除数据：可通过系统应用设置清除空间水族馆数据，或卸载应用，删除本机账号。此操作无法恢复。")
 Text("5. 外部页面：主动点击 MindSoul 官网后，由浏览器打开外部网站，该网站的数据处理规则需另行查看。本说明仅覆盖本应用功能，不替代 PICO 系统自身的隐私说明。")
 }else{
 Text("1. 空间水族馆提供海洋生物陪伴与交互体验。你可以选择游客模式，或注册本机测试账号。")
 Text("2. 本机账号仅用于本设备测试，不具备邮箱验证、找回密码或云端同步能力，请勿使用其他重要账号的密码。")
 Text("3. 脑机接口面板与脑电波形为模拟演示，不代表设备已连接，不用于医疗诊断或治疗。")
 Text("4. 体验进度可能在退出或升级后重置。请在周围空间安全、身体舒适时使用，感到不适时停止体验。")
 Text("5. 本说明适用于当前本机测试版本。后续如加入联网账号或真实设备采集，将提供相应更新说明。")
 }
 }
 Button(onClick={policy=null},modifier=Modifier.fillMaxWidth()){Text("关闭")}
 }
 })
 }
}

@Composable private fun GuestEntry(onClick:()->Unit,enabled:Boolean=true){
 val shape=RoundedCornerShape(24.dp)
 Button(onClick=onClick,enabled=enabled,shape=shape,
 colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,contentColor=PicoTheme.colorScheme.labelPrimary)){
 Text("游客登录 ↗")
 }
}
