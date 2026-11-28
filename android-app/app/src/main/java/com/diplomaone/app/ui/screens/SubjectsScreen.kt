package com.diplomaone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.diplomaone.app.data.Branch
import com.diplomaone.app.data.Repository
import com.diplomaone.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsScreen(
    branch: Branch,
    sem: String,
    onBack: () -> Unit,
    onSubjectClick: (String) -> Unit,
    onForward: () -> Unit
) {
    val codes = (branch.semesters[sem] ?: emptyList()).filter { Repository.sessionsFor(it).isNotEmpty() }
    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        TopAppBar(
            title = { Text("${branch.nameEn} — Semester $sem", color = androidx.compose.ui.graphics.Color.White, fontSize = 17.sp) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = androidx.compose.ui.graphics.Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Select a subject to see available solved papers.", fontSize = 14.sp, color = TextSecondary)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(codes) { code ->
                val name = Repository.subjectName(code)
                val pc = Repository.sessionsFor(code).size
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSubjectClick(code); onForward() },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Border)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp, 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$code  ·  $pc papers", fontSize = 13.sp, color = TextSecondary)
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = "View", tint = Primary)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
