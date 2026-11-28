package com.diplomaone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

@Composable
fun BranchesScreen(onBranchClick: (Branch) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        // Header
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                "Solved Papers",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Choose your branch to browse solved exam papers.",
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
        // Cards
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(Repository.branches) { branch ->
                val count = branch.semesters.values.sumOf { it.size }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onBranchClick(branch) },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Border)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp, 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(branch.nameEn, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Branch ${branch.code}  ·  $count subjects",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = "View", tint = Primary)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) } // space for banner
        }
    }
}
