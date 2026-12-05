package com.mc88.vela.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SetupScreen(bg: Color, accent: Color, onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(bg).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when(page) {
                    0 -> {
                        Text("V", fontSize = 120.sp, fontWeight = FontWeight.Thin, color = accent)
                        Text("Welcome to Vela", fontSize = 28.sp, color = accent, fontWeight = FontWeight.Bold)
                        Text("A minimal, monochrome experience.", color = accent.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                    }
                    1 -> {
                        Text("100% Ad-Free", fontSize = 32.sp, color = accent, fontWeight = FontWeight.Thin)
                        Spacer(Modifier.height(16.dp))
                        Text("No ads. No tracking. Pure focus on what matters.", color = accent.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                    }
                    2 -> {
                        Text("Permissions", fontSize = 32.sp, color = accent, fontWeight = FontWeight.Thin)
                        Spacer(Modifier.height(16.dp))
                        Text("Vela needs Accessibility permission solely for the 'Double Tap to Lock' feature. We do not collect any data.", color = accent.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                    }
                    3 -> {
                        Text("MC88", fontSize = 32.sp, color = accent, fontWeight = FontWeight.Thin)
                        Text("Version 1.0.2", color = accent.copy(alpha = 0.6f))
                        Spacer(Modifier.height(32.dp))
                        Text("MC88. ALL RIGHTS reserved.", fontSize = 12.sp, color = accent.copy(alpha = 0.4f))
                    }
                }
            }
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .size(if (i == pagerState.currentPage) 24.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(if (i == pagerState.currentPage) accent else accent.copy(alpha = 0.2f))
                )
            }
        }

        Button(
            onClick = {
                if (pagerState.currentPage == 3) onFinish()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent)
        ) {
            Text(if (pagerState.currentPage == 3) "Get Started" else "Next", color = bg)
        }
    }
}
