package com.diplomaone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diplomaone.app.data.PaperSession
import com.diplomaone.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    subjectName: String,
    subjectCode: String,
    sessions: List<PaperSession>,
    onBack: () -> Unit,
    onSessionClick: (PaperSession) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        TopAppBar(
            title = { Text(subjectName, color = androidx.compose.ui.graphics.Color.White, fontSize = 17.sp) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = androidx.compose.ui.graphics.Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(subjectCode, fontSize = 12.sp, color = TextSecondary, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Choose an exam session to read the solved paper.", fontSize = 14.sp, color = TextSecondary)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(sessions) { idx, sess ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSessionClick(sess) },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Border)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp, 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(sess.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (sess.isFree) FreeBg else PaidBg
                                ) {
                                    Text(
                                        if (sess.isFree) "FREE" else "PAID",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (sess.isFree) FreeGreen else PaidOrange,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = "Read", tint = Primary)
                    }
                }
                // Insert native ad card placeholder every 2 items (you integrate NativeAd in a real Compose AdView)
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
