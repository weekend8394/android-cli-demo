package com.example.timecapsule

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.timecapsule.ui.theme.TimeCapsuleTheme
import java.text.SimpleDateFormat
import java.util.*

// --- In-Memory Database ---
object InMemoryData {
    val capsules = mutableMapOf<String, Capsule>()
}

// --- Data Classes ---
data class Capsule(
    val message: String = "",
    val unlockDate: Long? = null
)

data class CapsuleInfo(val id: String, val capsule: Capsule)

// --- Navigation ---
sealed class Screen {
    object Nickname : Screen()
    object Home : Screen()
    object CreateCapsule : Screen()
    data class CapsuleDetail(val capsuleInfo: CapsuleInfo) : Screen()
}

// --- Main Activity ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimeCapsuleTheme {
                AppNavigation()
            }
        }
    }
}

// --- App Navigation ---
@Composable
fun AppNavigation() {
    var nickname by remember { mutableStateOf<String?>(null) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    val userCapsules = remember { mutableStateListOf<CapsuleInfo>() }

    // Removed LaunchedEffect for persistence

    when (val screen = currentScreen) {
        is Screen.Nickname -> NicknameScreen(onNicknameSet = { nickname = it; currentScreen = Screen.Home })
        is Screen.Home -> MainAppContent(
            nickname = nickname ?: "使用者",
            capsules = userCapsules,
            onAddCapsule = { capsuleInfo ->
                if (!userCapsules.any { it.id == capsuleInfo.id }) {
                    userCapsules.add(capsuleInfo)
                }
            },
            onCreateCapsuleClicked = { currentScreen = Screen.CreateCapsule },
            onCapsuleClicked = { currentScreen = Screen.CapsuleDetail(it) }
        )
        is Screen.CreateCapsule -> CreateCapsuleScreen(
            onNavigateBack = { currentScreen = Screen.Home },
            onCapsuleCreated = { capsuleInfo ->
                userCapsules.add(capsuleInfo)
                currentScreen = Screen.Home
            }
        )
        is Screen.CapsuleDetail -> CapsuleDetailScreen(capsuleInfo = screen.capsuleInfo, onNavigateBack = { currentScreen = Screen.Home })
    }
}

// --- Screens ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NicknameScreen(onNicknameSet: (String) -> Unit) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("歡迎來到時空膠囊") }) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("請為自己取一個暱稱", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 24.dp))
            OutlinedTextField(
                value = textFieldValue,
                onValueChange = { textFieldValue = it },
                label = { Text(" 暱稱") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onNicknameSet(textFieldValue.text) },
                modifier = Modifier.fillMaxWidth(),
                enabled = textFieldValue.text.isNotBlank()
            ) {
                Text("開始使用")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    nickname: String,
    capsules: List<CapsuleInfo>,
    onAddCapsule: (CapsuleInfo) -> Unit,
    onCreateCapsuleClicked: () -> Unit,
    onCapsuleClicked: (CapsuleInfo) -> Unit
) {
    var showRedeemDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("你好, $nickname") }) },
        floatingActionButton = { FloatingActionButton(onClick = onCreateCapsuleClicked) { Icon(Icons.Filled.Add, "創建膠囊") } }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (capsules.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("還沒有任何膠囊，\n點擊右下角按鈕創建一個，\n或兌換朋友的分享碼吧！", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                    items(items = capsules, key = { it.id }) { capsuleInfo ->
                        CapsuleListItem(capsuleInfo, onCapsuleClicked)
                    }
                }
            }
            Button(onClick = { showRedeemDialog = true }, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("兌換分享碼")
            }
        }
    }

    if (showRedeemDialog) {
        RedeemCodeDialog(
            onDismiss = { showRedeemDialog = false },
            onConfirm = { code ->
                redeemCapsule(code) { success, message, capsuleInfo ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    if (success && capsuleInfo != null) { onAddCapsule(capsuleInfo) }
                }
                showRedeemDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCapsuleScreen(onNavigateBack: () -> Unit, onCapsuleCreated: (CapsuleInfo) -> Unit) {
    var message by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showShareCodeDialog by remember { mutableStateOf<String?>(null) }
    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("創建新的時空膠囊") }, navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, "返回") } }) }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("寫下你的訊息...") },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                val formattedDate = selectedDateMillis?.let { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it)) } ?: "點此設定時間鎖"
                Text(formattedDate)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val newCapsule = Capsule(message = message, unlockDate = selectedDateMillis)
                    val shareCode = createCapsule(newCapsule)
                    onCapsuleCreated(CapsuleInfo(shareCode, newCapsule))
                    showShareCodeDialog = shareCode
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = message.isNotBlank() && selectedDateMillis != null
            ) {
                Text("完成並產生分享碼")
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("確定") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("取消") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showShareCodeDialog != null) {
        AlertDialog(
            onDismissRequest = { showShareCodeDialog = null },
            title = { Text("分享碼已產生！") },
            text = { Text("請將此分享碼傳給你的朋友：\n$showShareCodeDialog") },
            confirmButton = {
                TextButton(onClick = {
                    clipboardManager.setText(AnnotatedString(showShareCodeDialog!!))
                    showShareCodeDialog = null 
                }) { Text("複製並關閉") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapsuleDetailScreen(capsuleInfo: CapsuleInfo, onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("膠囊內容") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, "返回") } }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text(capsuleInfo.capsule.message, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// --- Helper Functions ---
fun fetchCapsuleById(id: String, onComplete: (CapsuleInfo?) -> Unit) {
    val capsule = InMemoryData.capsules[id]
    if (capsule != null) {
        onComplete(CapsuleInfo(id, capsule))
    } else {
        onComplete(null)
    }
}

private fun redeemCapsule(code: String, onComplete: (Boolean, String, CapsuleInfo?) -> Unit) {
    val capsule = InMemoryData.capsules[code]
    if (capsule != null) {
        onComplete(true, "膠囊已成功加入！", CapsuleInfo(code, capsule))
    } else {
        onComplete(false, "找不到這個膠囊分享碼。", null)
    }
}

private fun createCapsule(capsule: Capsule): String {
    val shareCode = "TC-" + (100000 + Random().nextInt(900000)).toString()
    InMemoryData.capsules[shareCode] = capsule
    return shareCode
}

// --- UI Components ---
@Composable
fun CapsuleListItem(capsuleInfo: CapsuleInfo, onCapsuleClicked: (CapsuleInfo) -> Unit) {
    val unlockDate = Date(capsuleInfo.capsule.unlockDate ?: 0)
    val isUnlockable = Date().after(unlockDate)
    val status = if(isUnlockable) "可以開啟！" else "鎖定於 " + SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(unlockDate)

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable(enabled = isUnlockable) { onCapsuleClicked(capsuleInfo) },
        colors = CardDefaults.cardColors(containerColor = if (isUnlockable) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = capsuleInfo.capsule.message.take(20) + "...", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = status, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemCodeDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) { /* ... */ }